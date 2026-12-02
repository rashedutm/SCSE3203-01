package com.segerapay.payout;

/** Life cycle: Submitted (customer claim) -> Pending Approval -> Credited | Rejected. Cancelled by officer. */
public enum PayoutStatus {
    SUBMITTED("Submitted", "secondary"),
    PENDING_APPROVAL("Pending Approval", "warning"),
    CREDITED("Credited", "success"),
    REJECTED("Rejected", "danger"),
    CANCELLED("Cancelled", "dark");

    private final String label;
    private final String badge;   // Bootstrap colour name used for the badge

    PayoutStatus(String label, String badge) { this.label = label; this.badge = badge; }
    public String getLabel() { return label; }
    public String getBadge() { return badge; }
    public boolean isEditable() { return this == SUBMITTED || this == PENDING_APPROVAL; }
}
