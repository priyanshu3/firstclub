package com.firstclub.membership.service;

import com.firstclub.membership.catalog.PlanCatalog;
import com.firstclub.membership.catalog.TierCatalog;
import com.firstclub.membership.concurrency.UserLockRegistry;
import com.firstclub.membership.event.EventPublisher;
import com.firstclub.membership.event.MembershipEvent;
import com.firstclub.membership.event.MembershipEventType;
import com.firstclub.membership.exception.IneligibleForUpgradeException;
import com.firstclub.membership.exception.InvalidMembershipStateException;
import com.firstclub.membership.exception.InvalidTierTransitionException;
import com.firstclub.membership.exception.UserNotSubscribedException;
import com.firstclub.membership.model.Membership;
import com.firstclub.membership.model.MembershipStatus;
import com.firstclub.membership.model.Plan;
import com.firstclub.membership.model.PlanType;
import com.firstclub.membership.model.Tier;
import com.firstclub.membership.model.TierLevel;
import com.firstclub.membership.repository.MembershipRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;


public final class DefaultMembershipService implements MembershipService {

    private final PlanCatalog planCatalog;
    private final TierCatalog tierCatalog;
    private final MembershipRepository membershipRepository;
    private final TierEvaluationService tierEvaluationService;
    private final EventPublisher eventPublisher;
    private final UserLockRegistry lockRegistry;
    private final Clock clock;

    public DefaultMembershipService(PlanCatalog planCatalog,
                                     TierCatalog tierCatalog,
                                     MembershipRepository membershipRepository,
                                     TierEvaluationService tierEvaluationService,
                                     EventPublisher eventPublisher,
                                     UserLockRegistry lockRegistry,
                                     Clock clock) {
        this.planCatalog = planCatalog;
        this.tierCatalog = tierCatalog;
        this.membershipRepository = membershipRepository;
        this.tierEvaluationService = tierEvaluationService;
        this.eventPublisher = eventPublisher;
        this.lockRegistry = lockRegistry;
        this.clock = clock;
    }

    @Override
    public List<Plan> getPlans() {
        return planCatalog.getAll();
    }

    @Override
    public List<Tier> getTiers() {
        return tierCatalog.getAllAscending();
    }

    @Override
    public Membership subscribe(String userId, PlanType planType) {
        return lockRegistry.withLock(userId, () -> {
            Instant now = clock.instant();
            Optional<Membership> currentOpt = freshCurrent(userId, now);
            if (currentOpt.isPresent() && currentOpt.get().isActive()) {
                throw new InvalidMembershipStateException(
                        "User " + userId + " already has an active membership; cancel it before resubscribing");
            }

            Plan plan = planCatalog.get(planType);
            Tier tier = tierEvaluationService.evaluateBestEligibleTier(userId);

            Membership membership = Membership.builder()
                    .userId(userId)
                    .planType(planType)
                    .tierLevel(tier.getLevel())
                    .status(MembershipStatus.ACTIVE)
                    .startDate(now)
                    .expiryDate(now.plus(plan.getDurationInDays(), ChronoUnit.DAYS))
                    .autoRenew(true)
                    .build();

            membershipRepository.append(membership);
            eventPublisher.publish(new MembershipEvent(MembershipEventType.SUBSCRIBED, userId,
                    currentOpt.orElse(null), membership));
            return membership;
        });
    }

    @Override
    public Membership upgradeTier(String userId) {
        return lockRegistry.withLock(userId, () -> {
            Membership current = requireActive(userId);
            Tier eligibleTier = tierEvaluationService.evaluateBestEligibleTier(userId);

            if (!eligibleTier.getLevel().isHigherThan(current.getTierLevel())) {
                throw new IneligibleForUpgradeException(
                        "User " + userId + " is not yet eligible for a tier above " + current.getTierLevel());
            }

            Membership updated = current.toBuilder().tierLevel(eligibleTier.getLevel()).build();
            membershipRepository.append(updated);
            eventPublisher.publish(new MembershipEvent(MembershipEventType.UPGRADED, userId, current, updated));
            return updated;
        });
    }

    @Override
    public Membership downgradeTier(String userId, TierLevel targetTier) {
        return lockRegistry.withLock(userId, () -> {
            Membership current = requireActive(userId);
            if (!targetTier.isLowerThan(current.getTierLevel())) {
                throw new InvalidTierTransitionException(
                        "Target tier " + targetTier + " is not lower than current tier " + current.getTierLevel());
            }
            // Ensures the target tier actually exists in the catalog.
            tierCatalog.get(targetTier);

            Membership updated = current.toBuilder().tierLevel(targetTier).build();
            membershipRepository.append(updated);
            eventPublisher.publish(new MembershipEvent(MembershipEventType.DOWNGRADED, userId, current, updated));
            return updated;
        });
    }

    @Override
    public Membership cancel(String userId) {
        return lockRegistry.withLock(userId, () -> {
            Membership current = requireActive(userId);
            if (!current.getStatus().canTransitionTo(MembershipStatus.CANCELLED)) {
                throw new InvalidMembershipStateException("Cannot cancel membership in status " + current.getStatus());
            }
            Membership updated = current.toBuilder().status(MembershipStatus.CANCELLED).build();
            membershipRepository.append(updated);
            eventPublisher.publish(new MembershipEvent(MembershipEventType.CANCELLED, userId, current, updated));
            return updated;
        });
    }

    @Override
    public Optional<Membership> getCurrentMembership(String userId) {
        return lockRegistry.withLock(userId, () -> freshCurrent(userId, clock.instant()));
    }

    /** Package-visible so OrderActivityService can reuse it without a redundant lock (it already holds the lock). */
    Membership requireActive(String userId) {
        Membership current = freshCurrent(userId, clock.instant())
                .orElseThrow(() -> new UserNotSubscribedException("User " + userId + " has no membership on record"));
        if (!current.isActive()) {
            throw new InvalidMembershipStateException("User " + userId + " has no active membership (status=" + current.getStatus() + ")");
        }
        return current;
    }

    /**
     * Returns the current record, lazily flipping ACTIVE-but-past-expiry
     * records to EXPIRED first. Caller must already hold the user's lock.
     */
    private Optional<Membership> freshCurrent(String userId, Instant now) {
        Optional<Membership> currentOpt = membershipRepository.getCurrent(userId);
        if (currentOpt.isEmpty()) {
            return currentOpt;
        }
        Membership current = currentOpt.get();
        if (current.isActive() && current.isExpiredAsOf(now)) {
            Membership expired = current.toBuilder().status(MembershipStatus.EXPIRED).build();
            membershipRepository.append(expired);
            eventPublisher.publish(new MembershipEvent(MembershipEventType.EXPIRED, userId, current, expired));
            return Optional.of(expired);
        }
        return Optional.of(current);
    }

    UserLockRegistry getLockRegistry() {
        return lockRegistry;
    }
}
