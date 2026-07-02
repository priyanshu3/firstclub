package com.firstclub.membership.benefit;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;


public final class BenefitFactory {

    private final Map<BenefitType, Function<BenefitConfig, Benefit>> creators = new ConcurrentHashMap<>();

    public BenefitFactory() {
        register(BenefitType.FREE_DELIVERY,
                cfg -> new FreeDeliveryBenefit(cfg.getBigDecimal("minOrderAmount", BigDecimal.ZERO)));
        register(BenefitType.PERCENTAGE_DISCOUNT,
                cfg -> new PercentageDiscountBenefit(cfg.getString("category"), cfg.getBigDecimal("percentage", BigDecimal.ZERO)));
        register(BenefitType.EARLY_ACCESS, cfg -> new EarlyAccessBenefit());
        register(BenefitType.PRIORITY_SUPPORT, cfg -> new PrioritySupportBenefit());
    }

    public void register(BenefitType type, Function<BenefitConfig, Benefit> creator) {
        creators.put(type, creator);
    }

    public Benefit create(BenefitConfig config) {
        Function<BenefitConfig, Benefit> creator = creators.get(config.getType());
        if (creator == null) {
            throw new IllegalArgumentException("No benefit creator registered for type: " + config.getType());
        }
        return creator.apply(config);
    }
}
