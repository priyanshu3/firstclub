package com.firstclub.membership.event;

import com.firstclub.membership.model.Membership;

import java.time.Instant;

public final class MembershipEvent {
    private final MembershipEventType type;
    private final String userId;
    private final Membership previous;
    private final Membership current;
    private final Instant occurredAt;

    public MembershipEvent(MembershipEventType type, String userId, Membership previous, Membership current) {
        this.type = type;
        this.userId = userId;
        this.previous = previous;
        this.current = current;
        this.occurredAt = Instant.now();
    }

    public MembershipEventType getType() {
        return type;
    }

    public String getUserId() {
        return userId;
    }

    public Membership getPrevious() {
        return previous;
    }

    public Membership getCurrent() {
        return current;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    @Override
    public String toString() {
        return "[EVENT] " + type + " user=" + userId
                + (previous != null ? " " + previous.getTierLevel() + "->" : " ->")
                + (current != null ? current.getTierLevel() : "?")
                + " status=" + (current != null ? current.getStatus() : "?");
    }
}
