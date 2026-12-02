package com.segerapay.payout;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Form backing object for Create / Edit Payout and Submit Claim, checked with Bean Validation. */
public class PayoutForm {

    @NotBlank(message = "Please choose a customer")
    private String customerEmail;

    @NotNull(message = "Please choose a payout type")
    private PayoutType type;

    @NotNull(message = "Please enter an amount")
    @DecimalMin(value = "1.00", message = "Amount must be at least RM 1.00")
    @DecimalMax(value = "1000000.00", message = "Amount cannot exceed RM 1,000,000")
    private BigDecimal amount;

    @Size(max = 500, message = "Remarks must be 500 characters or fewer")
    private String remarks;

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public PayoutType getType() { return type; }
    public void setType(PayoutType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
