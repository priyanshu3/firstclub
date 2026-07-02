package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

public final class MinOrderCountCriteria implements TierUpgradeCriteria {
    private final int minOrders;

    public MinOrderCountCriteria(int minOrders) {
        this.minOrders = minOrders;
    }

    @Override
    public boolean isEligible(UserActivitySnapshot snapshot) {
        return snapshot.getLifetimeOrderCount() >= minOrders;
    }

    @Override
    public String describe() {
        return "lifetime orders >= " + minOrders;
    }
}
