package com.firstclub.membership.benefit;


public interface Benefit {
    BenefitType getType();

    void applyTo(CheckoutContext context);

    String describe();
}
