package com.segerapay.wallet;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class WithdrawalForm {
    @NotBlank(message = "Choose a linked bank account.")
    private String accountId;

    @NotNull(message = "Enter an amount.")
    @DecimalMin(value = "0.01", message = "The minimum withdrawal is RM 0.01.")
    private BigDecimal amount;

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
