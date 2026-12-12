package com.segerapay.policy;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class DonationForm {
    @NotBlank(message = "Please choose a charity")
    private String charityId;

    @NotNull(message = "Please enter a donation amount")
    @DecimalMin(value = "1.00", message = "Donation must be at least RM 1.00")
    private BigDecimal amount;

    public String getCharityId() { return charityId; }
    public void setCharityId(String charityId) { this.charityId = charityId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
