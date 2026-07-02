package com.firstclub.membership.benefit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;


public final class CheckoutContext {
    private final String userId;
    private final BigDecimal cartAmount;
    private final String category;

    private boolean freeDeliveryApplied = false;
    private BigDecimal discountPercentage = BigDecimal.ZERO;
    private boolean earlyAccessGranted = false;
    private boolean prioritySupportGranted = false;
    private final List<String> appliedBenefitDescriptions = new ArrayList<>();

    public CheckoutContext(String userId, BigDecimal cartAmount, String category) {
        this.userId = userId;
        this.cartAmount = cartAmount;
        this.category = category;
    }

    public String getUserId() {
        return userId;
    }

    public BigDecimal getCartAmount() {
        return cartAmount;
    }

    public String getCategory() {
        return category;
    }

    public void markFreeDelivery(String description) {
        this.freeDeliveryApplied = true;
        appliedBenefitDescriptions.add(description);
    }

    public void applyDiscountPercentage(BigDecimal percentage, String description) {
        if (percentage.compareTo(this.discountPercentage) > 0) {
            this.discountPercentage = percentage;
        }
        appliedBenefitDescriptions.add(description);
    }

    public void grantEarlyAccess(String description) {
        this.earlyAccessGranted = true;
        appliedBenefitDescriptions.add(description);
    }

    public void grantPrioritySupport(String description) {
        this.prioritySupportGranted = true;
        appliedBenefitDescriptions.add(description);
    }

    public boolean isFreeDeliveryApplied() {
        return freeDeliveryApplied;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public boolean isEarlyAccessGranted() {
        return earlyAccessGranted;
    }

    public boolean isPrioritySupportGranted() {
        return prioritySupportGranted;
    }

    public List<String> getAppliedBenefitDescriptions() {
        return appliedBenefitDescriptions;
    }

    public BigDecimal getDiscountAmount() {
        return cartAmount.multiply(discountPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getFinalPayableAmount() {
        return cartAmount.subtract(getDiscountAmount()).max(BigDecimal.ZERO);
    }
}
