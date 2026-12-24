package com.segerapay.wallet;

public record BankAccount(String id, String bankName, String accountNumber, String holderName) {
    public String maskedAccountNumber() {
        int visibleDigits = Math.min(4, accountNumber.length());
        return "*".repeat(Math.max(0, accountNumber.length() - visibleDigits))
                + accountNumber.substring(accountNumber.length() - visibleDigits);
    }
}
