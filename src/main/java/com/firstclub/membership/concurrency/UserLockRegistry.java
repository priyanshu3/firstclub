package com.firstclub.membership.concurrency;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;


public final class UserLockRegistry {
    private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public ReentrantLock lockFor(String userId) {
        return locks.computeIfAbsent(userId, k -> new ReentrantLock());
    }

    /** Runs the given action while holding the lock for userId, always releasing it afterward. */
    public <T> T withLock(String userId, java.util.function.Supplier<T> action) {
        ReentrantLock lock = lockFor(userId);
        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }

    public void withLock(String userId, Runnable action) {
        ReentrantLock lock = lockFor(userId);
        lock.lock();
        try {
            action.run();
        } finally {
            lock.unlock();
        }
    }
}
