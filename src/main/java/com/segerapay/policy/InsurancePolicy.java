package com.segerapay.policy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InsurancePolicy(
        String id,
        String customerEmail,
        String productName,
        String planType,
        BigDecimal coverageAmount,
        BigDecimal annualContribution,
        PolicyStatus status,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate nextPaymentDate,
        String beneficiary,
        String description,
        List<String> benefits,
        boolean investmentPlan,
        BigDecimal investmentValue) {

    public InsurancePolicy(String id, String customerEmail, String productName, String planType,
                           BigDecimal coverageAmount, BigDecimal annualContribution, PolicyStatus status,
                           LocalDate startDate, LocalDate endDate, LocalDate nextPaymentDate,
                           String beneficiary, String description, List<String> benefits) {
        this(id, customerEmail, productName, planType, coverageAmount, annualContribution, status,
                startDate, endDate, nextPaymentDate, beneficiary, description, benefits, false, BigDecimal.ZERO);
    }
}
