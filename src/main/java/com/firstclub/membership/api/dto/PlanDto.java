package com.firstclub.membership.api.dto;

import com.firstclub.membership.model.Plan;

import java.math.BigDecimal;

public record PlanDto(String planType, BigDecimal price, int durationInDays) {
    public static PlanDto from(Plan plan) {
        return new PlanDto(plan.getPlanType().name(), plan.getPrice(), plan.getDurationInDays());
    }
}
