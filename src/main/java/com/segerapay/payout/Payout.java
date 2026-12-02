package com.segerapay.payout;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A payout entitlement (proposal 6.2.1). Phase 2: becomes a JPA @Entity.
 */
public class Payout {
    private String id;
    private DemoCustomer customer;
    private PayoutType type;
    private BigDecimal amount;
    private PayoutStatus status;
    private String remarks;
    private String source;              // "Claims officer" or "Customer claim"
    private String createdBy;           // maker
    private LocalDateTime createdAt;
    private int riskScore;
    private RiskLevel riskLevel = RiskLevel.LOW;
    private List<String> riskReasons = new ArrayList<>();
    private String decisionBy;          // checker
    private LocalDateTime decisionAt;
    private String decisionRemarks;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public DemoCustomer getCustomer() { return customer; }
    public void setCustomer(DemoCustomer customer) { this.customer = customer; }
    public PayoutType getType() { return type; }
    public void setType(PayoutType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PayoutStatus getStatus() { return status; }
    public void setStatus(PayoutStatus status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public List<String> getRiskReasons() { return riskReasons; }
    public void setRiskReasons(List<String> riskReasons) { this.riskReasons = riskReasons; }
    public String getDecisionBy() { return decisionBy; }
    public void setDecisionBy(String decisionBy) { this.decisionBy = decisionBy; }
    public LocalDateTime getDecisionAt() { return decisionAt; }
    public void setDecisionAt(LocalDateTime decisionAt) { this.decisionAt = decisionAt; }
    public String getDecisionRemarks() { return decisionRemarks; }
    public void setDecisionRemarks(String decisionRemarks) { this.decisionRemarks = decisionRemarks; }

    /** Progress step for the customer tracker: 1 Submitted, 2 Under review, 3 Credited. */
    public int getProgressStep() {
        return switch (status) {
            case SUBMITTED -> 1;
            case PENDING_APPROVAL -> 2;
            case CREDITED -> 3;
            case REJECTED, CANCELLED -> 2;
        };
    }
}
