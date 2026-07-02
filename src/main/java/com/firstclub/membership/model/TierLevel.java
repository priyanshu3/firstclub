package com.firstclub.membership.model;


public enum TierLevel {
    SILVER,
    GOLD,
    PLATINUM;

    public int rank() {
        return ordinal();
    }

    public boolean isHigherThan(TierLevel other) {
        return this.rank() > other.rank();
    }

    public boolean isLowerThan(TierLevel other) {
        return this.rank() < other.rank();
    }
}
