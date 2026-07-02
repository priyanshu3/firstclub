package com.firstclub.membership.service;

import com.firstclub.membership.benefit.CheckoutContext;

import java.math.BigDecimal;

public interface BenefitApplicationService {
    CheckoutContext applyBenefits(String userId, BigDecimal cartAmount, String category);
}
