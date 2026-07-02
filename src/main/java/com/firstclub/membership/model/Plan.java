package com.firstclub.membership.model;

import java.math.BigDecimal;
import java.util.Objects;


public final class Plan {
    private final PlanType planType;
    private final BigDecimal price;
    private final int durationInDays;

    public Plan(PlanType planType, BigDecimal price, int durationInDays) {
        this.planType = Objects.requireNonNull(planType, "planType");
        this.price = Objects.requireNonNull(price, "price");
        if (durationInDays <= 0) {
            throw new IllegalArgumentException("durationInDays must be positive");
        }
        this.durationInDays = durationInDays;
    }

    public PlanType getPlanType() {
        return planType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getDurationInDays() {
        return durationInDays;
    }

    @Override
    public String toString() {
        return "Plan{" + planType + ", price=" + price + ", durationDays=" + durationInDays + '}';
    }
}
