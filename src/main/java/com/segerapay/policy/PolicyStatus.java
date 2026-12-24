package com.segerapay.policy;

public enum PolicyStatus {
    ACTIVE("Active", "success"),
    PENDING("Pending", "warning"),
    EXPIRED("Expired", "secondary");

    private final String label;
    private final String badge;

    PolicyStatus(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() { return label; }
    public String getBadge() { return badge; }
}
