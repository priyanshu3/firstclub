package com.firstclub.membership.catalog;

import com.firstclub.membership.exception.TierNotFoundException;
import com.firstclub.membership.model.Tier;
import com.firstclub.membership.model.TierLevel;
import com.firstclub.membership.model.UserActivitySnapshot;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class TierCatalog {
    private final Map<TierLevel, Tier> tiers = new ConcurrentHashMap<>();

    public void register(Tier tier) {
        tiers.put(tier.getLevel(), tier);
    }

    public Tier get(TierLevel level) {
        Tier tier = tiers.get(level);
        if (tier == null) {
            throw new TierNotFoundException("No tier registered for level: " + level);
        }
        return tier;
    }

    /** All tiers ordered lowest -> highest rank. */
    public List<Tier> getAllAscending() {
        return tiers.values().stream()
                .sorted(Comparator.comparingInt(t -> t.getLevel().rank()))
                .toList();
    }

    /** Highest-ranked tier whose criteria the snapshot satisfies. */
    public Tier resolveBestEligibleTier(UserActivitySnapshot snapshot) {
        List<Tier> descending = tiers.values().stream()
                .sorted(Comparator.comparingInt((Tier t) -> t.getLevel().rank()).reversed())
                .toList();
        for (Tier tier : descending) {
            if (tier.getUpgradeCriteria().isEligible(snapshot)) {
                return tier;
            }
        }
        // Should not happen if the base tier is registered with AlwaysEligibleCriteria.
        throw new TierNotFoundException("No eligible tier found - is a base tier registered with AlwaysEligibleCriteria?");
    }

    public Optional<Tier> next(TierLevel current) {
        return getAllAscending().stream()
                .filter(t -> t.getLevel().rank() == current.rank() + 1)
                .findFirst();
    }
}
