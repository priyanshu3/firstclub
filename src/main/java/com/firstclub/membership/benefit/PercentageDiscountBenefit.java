package com.firstclub.membership.benefit;

import java.math.BigDecimal;

public final class PercentageDiscountBenefit implements Benefit {
    private final String category;
    private final BigDecimal percentage;

    public PercentageDiscountBenefit(String category, BigDecimal percentage) {
        this.category = category;
        this.percentage = percentage;
    }

    @Override
    public BenefitType getType() {
        return BenefitType.PERCENTAGE_DISCOUNT;
    }

    @Override
    public void applyTo(CheckoutContext context) {
        boolean categoryMatches = category == null || category.equalsIgnoreCase(context.getCategory());
        if (categoryMatches) {
            context.applyDiscountPercentage(percentage, describe());
        }
    }

    @Override
    public String describe() {
        return percentage + "% off" + (category == null ? " on all items" : " on " + category);
    }
}
