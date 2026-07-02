package com.firstclub.membership.benefit;

public final class PrioritySupportBenefit implements Benefit {
    @Override
    public BenefitType getType() {
        return BenefitType.PRIORITY_SUPPORT;
    }

    @Override
    public void applyTo(CheckoutContext context) {
        context.grantPrioritySupport(describe());
    }

    @Override
    public String describe() {
        return "Priority customer support";
    }
}
