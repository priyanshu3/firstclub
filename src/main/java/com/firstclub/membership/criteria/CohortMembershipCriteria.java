package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

public final class CohortMembershipCriteria implements TierUpgradeCriteria {
    private final String cohort;

    public CohortMembershipCriteria(String cohort) {
        this.cohort = cohort;
    }

    @Override
    public boolean isEligible(UserActivitySnapshot snapshot) {
        return snapshot.getCohorts().contains(cohort);
    }

    @Override
    public String describe() {
        return "member of cohort '" + cohort + "'";
    }
}
