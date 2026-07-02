package com.firstclub.membership.benefit;

import java.math.BigDecimal;

public final class FreeDeliveryBenefit implements Benefit {
    private final BigDecimal minOrderAmount;

    public FreeDeliveryBenefit(BigDecimal minOrderAmount) {
        this.minOrderAmount = minOrderAmount == null ? BigDecimal.ZERO : minOrderAmount;
    }

    @Override
    public BenefitType getType() {
        return BenefitType.FREE_DELIVERY;
    }

    @Override
    public void applyTo(CheckoutContext context) {
        if (context.getCartAmount().compareTo(minOrderAmount) >= 0) {
            context.markFreeDelivery(describe());
        }
    }

    @Override
    public String describe() {
        return "Free delivery on orders above " + minOrderAmount;
    }
}
