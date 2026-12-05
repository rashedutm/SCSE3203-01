package com.segerapay.wallet;

public enum TransactionType {
    CREDIT("Credit"),
    DEBIT("Debit");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
