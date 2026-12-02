package com.segerapay.payout;

public enum PayoutType {
    CLAIM("Claim"),
    POLICY_SURRENDER("Policy Surrender"),
    TAKAFUL_SURPLUS("Takaful Surplus"),
    REFUND("Refund"),
    CASHBACK("Cashback");

    private final String label;
    PayoutType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
