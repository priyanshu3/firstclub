package com.firstclub.membership.criteria;

import com.firstclub.membership.model.UserActivitySnapshot;

import java.util.List;
import java.util.stream.Collectors;

public final class AndCriteria implements TierUpgradeCriteria {
    private final List<TierUpgradeCriteria> children;

    public AndCriteria(List<TierUpgradeCriteria> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public boolean isEligible(UserActivitySnapshot snapshot) {
        return children.stream().allMatch(c -> c.isEligible(snapshot));
    }

    @Override
    public String describe() {
        return "(" + children.stream().map(TierUpgradeCriteria::describe).collect(Collectors.joining(" AND ")) + ")";
    }
}
