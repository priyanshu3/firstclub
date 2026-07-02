package com.firstclub.membership.service;

import com.firstclub.membership.catalog.TierCatalog;
import com.firstclub.membership.model.Tier;
import com.firstclub.membership.model.UserActivitySnapshot;
import com.firstclub.membership.repository.UserActivityRepository;

public final class DefaultTierEvaluationService implements TierEvaluationService {
    private final TierCatalog tierCatalog;
    private final UserActivityRepository userActivityRepository;

    public DefaultTierEvaluationService(TierCatalog tierCatalog, UserActivityRepository userActivityRepository) {
        this.tierCatalog = tierCatalog;
        this.userActivityRepository = userActivityRepository;
    }

    @Override
    public Tier evaluateBestEligibleTier(String userId) {
        UserActivitySnapshot snapshot = userActivityRepository.getOrCreate(userId);
        return tierCatalog.resolveBestEligibleTier(snapshot);
    }
}
