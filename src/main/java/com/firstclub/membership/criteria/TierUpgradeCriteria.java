package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

public interface TierUpgradeCriteria {
    boolean isEligible(UserActivitySnapshot snapshot);

    String describe();
}
