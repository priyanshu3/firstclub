package com.firstclub.membership.service;

import com.firstclub.membership.concurrency.UserLockRegistry;
import com.firstclub.membership.exception.IneligibleForUpgradeException;
import com.firstclub.membership.model.Membership;
import com.firstclub.membership.model.UserActivitySnapshot;
import com.firstclub.membership.repository.UserActivityRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.YearMonth;
import java.util.Optional;


public final class DefaultOrderActivityService implements OrderActivityService {

    private final UserActivityRepository userActivityRepository;
    private final MembershipService membershipService;
    private final UserLockRegistry lockRegistry;
    private final Clock clock;

    public DefaultOrderActivityService(UserActivityRepository userActivityRepository,
                                        MembershipService membershipService,
                                        UserLockRegistry lockRegistry,
                                        Clock clock) {
        this.userActivityRepository = userActivityRepository;
        this.membershipService = membershipService;
        this.lockRegistry = lockRegistry;
        this.clock = clock;
    }

    @Override
    public void recordOrder(String userId, BigDecimal orderValue) {
        lockRegistry.withLock(userId, () -> {
            UserActivitySnapshot snapshot = userActivityRepository.getOrCreate(userId);
            snapshot.recordOrder(orderValue, YearMonth.now(clock));

            Optional<Membership> current = membershipService.getCurrentMembership(userId);
            if (current.isPresent() && current.get().isActive()) {
                try {
                    membershipService.upgradeTier(userId);
                } catch (IneligibleForUpgradeException notYetEligible) {
                    // Expected in the common case - most orders don't cross a tier threshold.
                }
            }
        });
    }
}
