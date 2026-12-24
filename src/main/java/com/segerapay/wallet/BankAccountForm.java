package com.segerapay.wallet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class BankAccountForm {
    @NotBlank
    private String bankName;

    @NotBlank
    @Pattern(regexp = "[0-9]{8,20}", message = "Enter 8 to 20 digits.")
    private String accountNumber;

    @NotBlank
    @Size(max = 100)
    private String holderName;

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
}
