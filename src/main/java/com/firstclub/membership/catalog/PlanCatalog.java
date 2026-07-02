package com.firstclub.membership.catalog;

import com.firstclub.membership.exception.PlanNotFoundException;
import com.firstclub.membership.model.Plan;
import com.firstclub.membership.model.PlanType;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PlanCatalog {
    private final Map<PlanType, Plan> plans = new ConcurrentHashMap<>();

    public void register(Plan plan) {
        plans.put(plan.getPlanType(), plan);
    }

    public Plan get(PlanType planType) {
        Plan plan = plans.get(planType);
        if (plan == null) {
            throw new PlanNotFoundException("No plan registered for type: " + planType);
        }
        return plan;
    }

    public List<Plan> getAll() {
        Collection<Plan> values = plans.values();
        return values.stream()
                .sorted((a, b) -> Integer.compare(a.getDurationInDays(), b.getDurationInDays()))
                .toList();
    }
}
