package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

public final class AlwaysEligibleCriteria implements TierUpgradeCriteria {
    @Override
    public boolean isEligible(UserActivitySnapshot snapshot) {
        return true;
    }

    @Override
    public String describe() {
        return "always eligible (entry tier)";
    }
}
