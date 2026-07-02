package com.firstclub.membership.repository;

import com.firstclub.membership.model.Membership;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryMembershipRepository implements MembershipRepository {
    private final Map<String, CopyOnWriteArrayList<Membership>> store = new ConcurrentHashMap<>();

    @Override
    public void append(Membership membership) {
        store.computeIfAbsent(membership.getUserId(), k -> new CopyOnWriteArrayList<>())
                .add(membership);
    }

    @Override
    public Optional<Membership> getCurrent(String userId) {
        List<Membership> history = store.get(userId);
        if (history == null || history.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(history.get(history.size() - 1));
    }

    @Override
    public List<Membership> getHistory(String userId) {
        List<Membership> history = store.get(userId);
        return history == null ? List.of() : List.copyOf(history);
    }
}
