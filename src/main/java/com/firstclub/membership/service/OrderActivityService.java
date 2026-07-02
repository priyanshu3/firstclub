package com.firstclub.membership.service;

import java.math.BigDecimal;

public interface OrderActivityService {
    void recordOrder(String userId, BigDecimal orderValue);
}
