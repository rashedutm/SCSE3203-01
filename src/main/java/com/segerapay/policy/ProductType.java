package com.segerapay.policy;

public enum ProductType {
    BALANCED("Balanced"),
    GROWTH("Growth"),
    INCOME("Income"),
    MONEY_MARKET("Money Market");

    private final String label;

    ProductType(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}
