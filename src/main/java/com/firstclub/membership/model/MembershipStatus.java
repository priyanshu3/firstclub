package com.firstclub.membership.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum MembershipStatus {
    ACTIVE,
    CANCELLED,
    EXPIRED;

    private static final Map<MembershipStatus, Set<MembershipStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(MembershipStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(ACTIVE, EnumSet.of(ACTIVE, CANCELLED, EXPIRED));
        ALLOWED_TRANSITIONS.put(CANCELLED, EnumSet.noneOf(MembershipStatus.class));
        ALLOWED_TRANSITIONS.put(EXPIRED, EnumSet.noneOf(MembershipStatus.class));
    }

    public boolean canTransitionTo(MembershipStatus target) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }
}
