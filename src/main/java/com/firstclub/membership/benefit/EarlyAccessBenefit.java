package com.firstclub.membership.benefit;

public final class EarlyAccessBenefit implements Benefit {
    @Override
    public BenefitType getType() {
        return BenefitType.EARLY_ACCESS;
    }

    @Override
    public void applyTo(CheckoutContext context) {
        context.grantEarlyAccess(describe());
    }

    @Override
    public String describe() {
        return "Early access to sales & exclusive deals";
    }
}
