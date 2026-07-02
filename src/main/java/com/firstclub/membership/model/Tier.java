package com.firstclub.membership.model;

import com.firstclub.membership.benefit.Benefit;
import com.firstclub.membership.criteria.TierUpgradeCriteria;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Tier {
    private final TierLevel level;
    private final List<Benefit> benefits;
    private final TierUpgradeCriteria upgradeCriteria;

    public Tier(TierLevel level, List<Benefit> benefits, TierUpgradeCriteria upgradeCriteria) {
        this.level = Objects.requireNonNull(level, "level");
        this.benefits = List.copyOf(benefits);
        this.upgradeCriteria = Objects.requireNonNull(upgradeCriteria, "upgradeCriteria");
    }

    public TierLevel getLevel() {
        return level;
    }

    public List<Benefit> getBenefits() {
        return Collections.unmodifiableList(benefits);
    }

    public TierUpgradeCriteria getUpgradeCriteria() {
        return upgradeCriteria;
    }

    @Override
    public String toString() {
        return "Tier{" + level + ", benefits=" + benefits.size() + ", criteria=" + upgradeCriteria.describe() + '}';
    }
}
