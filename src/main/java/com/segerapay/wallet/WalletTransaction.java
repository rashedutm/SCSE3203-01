package com.segerapay.wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletTransaction(
        String id,
        LocalDateTime date,
        String description,
        String reference,
        BigDecimal amount,
        BigDecimal balance,
        TransactionType type) {
}
