package com.firstclub.membership.service;

import com.firstclub.membership.model.Tier;

public interface TierEvaluationService {
    Tier evaluateBestEligibleTier(String userId);
}
