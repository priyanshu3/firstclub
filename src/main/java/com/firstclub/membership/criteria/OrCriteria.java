package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

import java.util.List;
import java.util.stream.Collectors;

public final class OrCriteria implements TierUpgradeCriteria {
    private final List<TierUpgradeCriteria> children;

    public OrCriteria(List<TierUpgradeCriteria> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public boolean isEligible(UserActivitySnapshot snapshot) {
        return children.stream().anyMatch(c -> c.isEligible(snapshot));
    }

    @Override
    public String describe() {
        return "(" + children.stream().map(TierUpgradeCriteria::describe).collect(Collectors.joining(" OR ")) + ")";
    }
}
