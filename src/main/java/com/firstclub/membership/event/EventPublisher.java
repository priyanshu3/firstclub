package com.firstclub.membership.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventPublisher {
    private final List<MembershipEventListener> listeners = new CopyOnWriteArrayList<>();

    public void register(MembershipEventListener listener) {
        listeners.add(listener);
    }

    public void publish(MembershipEvent event) {
        for (MembershipEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException ex) {
                System.err.println("Listener " + listener.getClass().getSimpleName() + " failed to process event: " + ex.getMessage());
            }
        }
    }
}
