package com.segerapay.policy;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Donation(
        String receiptNumber,
        String donorEmail,
        String donorName,
        String charityId,
        String charityName,
        String charityRegistrationNumber,
        BigDecimal amount,
        BigDecimal balanceAfter,
        LocalDateTime donatedAt) {
}
