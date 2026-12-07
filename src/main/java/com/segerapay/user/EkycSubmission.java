package com.segerapay.user;

import java.time.LocalDateTime;

public record EkycSubmission(
        String id,
        String customerEmail,
        String fullName,
        String icNumber,
        String address,
        String documentName,
        String status,
        LocalDateTime submittedAt,
        String remarks
) {
}
