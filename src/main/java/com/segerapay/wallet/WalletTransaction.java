package com.segerapay.wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletTransaction(
        String id,
        String customerEmail,
        String type,
        String description,
        String reference,
        BigDecimal amount,
        BigDecimal balanceAfter,
        LocalDateTime createdAt) {
}
