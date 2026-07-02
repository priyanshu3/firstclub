package com.firstclub.membership.service;

import com.firstclub.membership.model.Membership;
import com.firstclub.membership.model.Plan;
import com.firstclub.membership.model.PlanType;
import com.firstclub.membership.model.Tier;
import com.firstclub.membership.model.TierLevel;

import java.util.List;
import java.util.Optional;

public interface MembershipService {

    List<Plan> getPlans();

    List<Tier> getTiers();

    /**
     * Subscribes a user to a plan. Tier is NOT freely chosen by the caller -
     * it is computed from the user's current activity/cohort eligibility
     * (defaulting to the base tier for a brand-new user). See
     * DefaultMembershipService for the rationale.
     */
    Membership subscribe(String userId, PlanType planType);

    /** Re-evaluates eligibility and moves the user up one tier if they now qualify. */
    Membership upgradeTier(String userId);

    /** Voluntary, always-permitted move to a lower tier. */
    Membership downgradeTier(String userId, TierLevel targetTier);

    Membership cancel(String userId);

    /** Returns the current membership, lazily flipping it to EXPIRED first if its expiry date has passed. */
    Optional<Membership> getCurrentMembership(String userId);
}
