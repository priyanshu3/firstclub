package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

import java.math.BigDecimal;

public final class MinMonthlyOrderValueCriteria implements TierUpgradeCriteria {
    private final BigDecimal minMonthlyValue;

    public MinMonthlyOrderValueCriteria(BigDecimal minMonthlyValue) {
        this.minMonthlyValue = minMonthlyValue;
    }

    @Override
    public boolean isEligible(UserActivitySnapshot snapshot) {
        return snapshot.getCurrentMonthOrderValue().compareTo(minMonthlyValue) >= 0;
    }

    @Override
    public String describe() {
        return "current month order value >= " + minMonthlyValue;
    }
}
