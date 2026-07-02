package com.firstclub.membership.api.dto;

import com.firstclub.membership.benefit.CheckoutContext;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutResultDto(BigDecimal cartAmount, BigDecimal discountPercentage, BigDecimal discountAmount,
                                 BigDecimal finalPayableAmount, boolean freeDelivery, boolean earlyAccess,
                                 boolean prioritySupport, List<String> appliedBenefits) {
    public static CheckoutResultDto from(CheckoutContext ctx) {
        return new CheckoutResultDto(
                ctx.getCartAmount(), ctx.getDiscountPercentage(), ctx.getDiscountAmount(),
                ctx.getFinalPayableAmount(), ctx.isFreeDeliveryApplied(), ctx.isEarlyAccessGranted(),
                ctx.isPrioritySupportGranted(), ctx.getAppliedBenefitDescriptions());
    }
}
