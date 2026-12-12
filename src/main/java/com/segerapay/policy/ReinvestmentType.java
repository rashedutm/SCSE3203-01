package com.segerapay.policy;

public enum ReinvestmentType {
    PREMIUM_PAYMENT("Existing policy premium"),
    NEW_POLICY("New policy purchase");

    private final String label;

    ReinvestmentType(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
