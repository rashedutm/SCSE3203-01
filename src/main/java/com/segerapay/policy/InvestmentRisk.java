package com.segerapay.policy;

public enum InvestmentRisk {
    LOW("Low", "success"),
    MODERATE("Moderate", "warning"),
    HIGH("High", "danger");

    private final String label;
    private final String badge;

    InvestmentRisk(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }

    public String getLabel() { return label; }
    public String getBadge() { return badge; }
}
