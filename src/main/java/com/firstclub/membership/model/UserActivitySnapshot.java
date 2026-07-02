package com.firstclub.membership.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashSet;
import java.util.Set;


public final class UserActivitySnapshot {
    private final String userId;
    private int lifetimeOrderCount;
    private BigDecimal currentMonthOrderValue;
    private YearMonth currentMonthKey;
    private final Set<String> cohorts;

    public UserActivitySnapshot(String userId) {
        this.userId = userId;
        this.lifetimeOrderCount = 0;
        this.currentMonthOrderValue = BigDecimal.ZERO;
        this.currentMonthKey = YearMonth.now();
        this.cohorts = new HashSet<>();
    }

    public String getUserId() {
        return userId;
    }

    public int getLifetimeOrderCount() {
        return lifetimeOrderCount;
    }

    public BigDecimal getCurrentMonthOrderValue() {
        return currentMonthOrderValue;
    }

    public Set<String> getCohorts() {
        return cohorts;
    }

    public void addCohort(String cohort) {
        cohorts.add(cohort);
    }

    /**
     * Records an order, rolling over the monthly value bucket if the calendar
     * month has changed since the last recorded order.
     */
    public void recordOrder(BigDecimal orderValue, YearMonth asOfMonth) {
        if (!asOfMonth.equals(currentMonthKey)) {
            currentMonthKey = asOfMonth;
            currentMonthOrderValue = BigDecimal.ZERO;
        }
        lifetimeOrderCount += 1;
        currentMonthOrderValue = currentMonthOrderValue.add(orderValue);
    }
}
