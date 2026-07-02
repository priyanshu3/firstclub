package com.firstclub.membership.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;


public final class Membership {
    private final String membershipId;
    private final String userId;
    private final PlanType planType;
    private final TierLevel tierLevel;
    private final MembershipStatus status;
    private final Instant startDate;
    private final Instant expiryDate;
    private final boolean autoRenew;
    private final Instant createdAt;
    private final int version;

    private Membership(Builder b) {
        this.membershipId = b.membershipId;
        this.userId = b.userId;
        this.planType = b.planType;
        this.tierLevel = b.tierLevel;
        this.status = b.status;
        this.startDate = b.startDate;
        this.expiryDate = b.expiryDate;
        this.autoRenew = b.autoRenew;
        this.createdAt = b.createdAt;
        this.version = b.version;
    }

    public String getMembershipId() {
        return membershipId;
    }

    public String getUserId() {
        return userId;
    }

    public PlanType getPlanType() {
        return planType;
    }

    public TierLevel getTierLevel() {
        return tierLevel;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getExpiryDate() {
        return expiryDate;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public int getVersion() {
        return version;
    }

    public boolean isExpiredAsOf(Instant now) {
        return now.isAfter(expiryDate);
    }

    public boolean isActive() {
        return status == MembershipStatus.ACTIVE;
    }

    /** Starts a new builder seeded with this record's values, for producing the next version. */
    public Builder toBuilder() {
        return new Builder()
                .userId(userId)
                .planType(planType)
                .tierLevel(tierLevel)
                .status(status)
                .startDate(startDate)
                .expiryDate(expiryDate)
                .autoRenew(autoRenew)
                .version(version + 1);
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String toString() {
        return "Membership{" + userId + ", plan=" + planType + ", tier=" + tierLevel
                + ", status=" + status + ", expiry=" + expiryDate + ", v" + version + '}';
    }

    public static final class Builder {
        private String membershipId;
        private String userId;
        private PlanType planType;
        private TierLevel tierLevel;
        private MembershipStatus status;
        private Instant startDate;
        private Instant expiryDate;
        private boolean autoRenew = true;
        private Instant createdAt;
        private int version = 1;

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder planType(PlanType planType) {
            this.planType = planType;
            return this;
        }

        public Builder tierLevel(TierLevel tierLevel) {
            this.tierLevel = tierLevel;
            return this;
        }

        public Builder status(MembershipStatus status) {
            this.status = status;
            return this;
        }

        public Builder startDate(Instant startDate) {
            this.startDate = startDate;
            return this;
        }

        public Builder expiryDate(Instant expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }

        public Builder autoRenew(boolean autoRenew) {
            this.autoRenew = autoRenew;
            return this;
        }

        public Builder createdAt(Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder version(int version) {
            this.version = version;
            return this;
        }

        public Membership build() {
            Objects.requireNonNull(userId, "userId");
            Objects.requireNonNull(planType, "planType");
            Objects.requireNonNull(tierLevel, "tierLevel");
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(startDate, "startDate");
            Objects.requireNonNull(expiryDate, "expiryDate");
            if (membershipId == null) {
                membershipId = UUID.randomUUID().toString();
            }
            if (createdAt == null) {
                createdAt = Instant.now();
            }
            return new Membership(this);
        }
    }
}
