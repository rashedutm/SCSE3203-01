package com.segerapay.policy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Reinvestment(
        String id,
        String customerEmail,
        ReinvestmentType type,
        String targetId,
        String targetName,
        BigDecimal amount,
        BigDecimal balanceAfter,
        LocalDateTime createdAt) {
}
