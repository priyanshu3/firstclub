package com.firstclub.membership.repository;

import com.firstclub.membership.model.UserActivitySnapshot;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryUserActivityRepository implements UserActivityRepository {
    private final Map<String, UserActivitySnapshot> snapshots = new ConcurrentHashMap<>();

    @Override
    public UserActivitySnapshot getOrCreate(String userId) {
        return snapshots.computeIfAbsent(userId, UserActivitySnapshot::new);
    }
}
