package com.segerapay.wallet;

import java.time.LocalDateTime;

public record Notification(String id, String message, LocalDateTime createdAt, boolean read) {
    public Notification asRead() {
        return new Notification(id, message, createdAt, true);
    }
}
