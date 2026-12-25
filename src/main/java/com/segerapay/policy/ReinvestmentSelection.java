package com.segerapay.policy;

public record ReinvestmentSelection(
        ReinvestmentType type,
        InsurancePolicy policy,
        ReinvestmentProduct product,
        String targetName) {
}
