package com.segerapay.policy;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductForm {
    @NotBlank(message = "Please enter a product name")
    @Size(max = 100, message = "Product name must be 100 characters or fewer")
    private String name;

    @NotNull(message = "Please choose a product type")
    private ProductType type;

    @NotNull(message = "Please enter an expected annual return")
    @DecimalMin(value = "0.00", message = "Expected return cannot be negative")
    @DecimalMax(value = "100.00", message = "Expected return cannot exceed 100%")
    private BigDecimal expectedReturn;

    @NotNull(message = "Please enter a minimum amount")
    @DecimalMin(value = "1.00", message = "Minimum amount must be at least RM 1.00")
    private BigDecimal minimumAmount;

    @NotNull(message = "Please choose a risk level")
    private InvestmentRisk riskLevel;

    @NotBlank(message = "Please enter a product description")
    @Size(max = 500, message = "Description must be 500 characters or fewer")
    private String description;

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
}
