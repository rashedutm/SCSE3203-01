package com.segerapay.policy;

import java.math.BigDecimal;

public class ReinvestmentProduct {
    private final String id;
    private String name;
    private ProductType type;
    private BigDecimal expectedReturn;
    private BigDecimal minimumAmount;
    private InvestmentRisk riskLevel;
    private String description;
    private boolean active;

    public ReinvestmentProduct(String id, String name, ProductType type, BigDecimal expectedReturn,
                               BigDecimal minimumAmount, InvestmentRisk riskLevel, String description, boolean active) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.expectedReturn = expectedReturn;
        this.minimumAmount = minimumAmount;
        this.riskLevel = riskLevel;
        this.description = description;
        this.active = active;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ProductType getType() { return type; }
    public void setType(ProductType type) { this.type = type; }
    public BigDecimal getExpectedReturn() { return expectedReturn; }
    public void setExpectedReturn(BigDecimal expectedReturn) { this.expectedReturn = expectedReturn; }
    public BigDecimal getMinimumAmount() { return minimumAmount; }
    public void setMinimumAmount(BigDecimal minimumAmount) { this.minimumAmount = minimumAmount; }
    public InvestmentRisk getRiskLevel() { return riskLevel; }
    public void setRiskLevel(InvestmentRisk riskLevel) { this.riskLevel = riskLevel; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
