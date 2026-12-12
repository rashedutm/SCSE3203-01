package com.segerapay.policy;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ReinvestmentForm {
    @NotNull(message = "Please choose a reinvestment purpose")
    private ReinvestmentType type = ReinvestmentType.NEW_POLICY;

    private String policyId;
    private String productId;

    @NotNull(message = "Please enter an amount")
    @DecimalMin(value = "1.00", message = "Amount must be at least RM 1.00")
    private BigDecimal amount;

    public ReinvestmentType getType() { return type; }
    public void setType(ReinvestmentType type) { this.type = type; }
    public String getPolicyId() { return policyId; }
    public void setPolicyId(String policyId) { this.policyId = policyId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
