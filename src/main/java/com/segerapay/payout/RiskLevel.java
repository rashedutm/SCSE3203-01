package com.segerapay.payout;

public enum RiskLevel {
    LOW("Low", "success"),
    MEDIUM("Medium", "warning"),
    HIGH("High", "danger");

    private final String label;
    private final String badge;

    RiskLevel(String label, String badge) { this.label = label; this.badge = badge; }
    public String getLabel() { return label; }
    public String getBadge() { return badge; }
}
