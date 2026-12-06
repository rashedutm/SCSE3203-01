package com.segerapay.wallet;

public enum WithdrawalStatus {
    PENDING("Pending", "warning"),
    PROCESSED("Processed", "success"),
    REJECTED("Rejected", "danger");

    private final String label;
    private final String badge;

    WithdrawalStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() {
        return label;
    }

    public String getBadge() {
        return badge;
    }
}
