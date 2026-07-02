package com.firstclub.membership.api.dto;

import com.firstclub.membership.model.Membership;

public record MembershipDto(String membershipId, String userId, String plan, String tier,
                             String status, String startDate, String expiryDate, int version) {
    public static MembershipDto from(Membership m) {
        return new MembershipDto(
                m.getMembershipId(), m.getUserId(), m.getPlanType().name(), m.getTierLevel().name(),
                m.getStatus().name(), m.getStartDate().toString(), m.getExpiryDate().toString(), m.getVersion());
    }
}
