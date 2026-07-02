package com.firstclub.membership.service;

import com.firstclub.membership.concurrency.UserLockRegistry;
import com.firstclub.membership.repository.UserActivityRepository;

public final class DefaultUserProfileService implements UserProfileService {

    private final UserActivityRepository userActivityRepository;
    private final UserLockRegistry lockRegistry;

    public DefaultUserProfileService(UserActivityRepository userActivityRepository, UserLockRegistry lockRegistry) {
        this.userActivityRepository = userActivityRepository;
        this.lockRegistry = lockRegistry;
    }

    @Override
    public void assignCohort(String userId, String cohort) {
        lockRegistry.withLock(userId, () -> userActivityRepository.getOrCreate(userId).addCohort(cohort));
    }
}
