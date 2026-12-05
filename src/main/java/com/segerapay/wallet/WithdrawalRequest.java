package com.segerapay.wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WithdrawalRequest(
        String id,
        String customerName,
        String customerEmail,
        BankAccount bankAccount,
        BigDecimal amount,
        WithdrawalStatus status,
        String remarks,
        LocalDateTime createdAt) {

    public WithdrawalRequest withDecision(WithdrawalStatus newStatus, String newRemarks) {
        return new WithdrawalRequest(id, customerName, customerEmail, bankAccount, amount,
                newStatus, newRemarks, createdAt);
    }
}
