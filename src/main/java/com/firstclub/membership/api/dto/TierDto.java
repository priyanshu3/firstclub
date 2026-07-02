package com.firstclub.membership.api.dto;

import com.firstclub.membership.model.Tier;

import java.util.List;

public record TierDto(String tierLevel, List<String> benefits, String eligibility) {
    public static TierDto from(Tier tier) {
        return new TierDto(
                tier.getLevel().name(),
                tier.getBenefits().stream().map(b -> b.describe()).toList(),
                tier.getUpgradeCriteria().describe());
    }
}
