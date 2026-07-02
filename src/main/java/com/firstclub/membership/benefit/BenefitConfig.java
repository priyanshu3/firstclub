package com.firstclub.membership.benefit;

import java.math.BigDecimal;
import java.util.Map;


public final class BenefitConfig {
    private final BenefitType type;
    private final Map<String, Object> params;

    public BenefitConfig(BenefitType type, Map<String, Object> params) {
        this.type = type;
        this.params = params == null ? Map.of() : params;
    }

    public BenefitType getType() {
        return type;
    }

    public String getString(String key) {
        Object v = params.get(key);
        return v == null ? null : v.toString();
    }

    public BigDecimal getBigDecimal(String key, BigDecimal defaultValue) {
        Object v = params.get(key);
        return v == null ? defaultValue : new BigDecimal(v.toString());
    }
}
