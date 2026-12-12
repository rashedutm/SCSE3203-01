package com.segerapay.policy;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class PolicyService {
    private final List<InsurancePolicy> policies = Collections.synchronizedList(new ArrayList<>(List.of(
            new InsurancePolicy("POL-2026-1001", "customer@segerapay.test", "Etiqa Family Takaful Secure",
                    "Family Takaful", new BigDecimal("250000.00"), new BigDecimal("2400.00"), PolicyStatus.ACTIVE,
                    LocalDate.of(2026, 1, 15), LocalDate.of(2036, 1, 14), LocalDate.of(2027, 1, 15),
                    "Ahmad Hakim", "Long-term family protection with takaful surplus sharing.",
                    List.of("Death and total permanent disability coverage", "Annual takaful surplus eligibility", "Worldwide protection")),
            new InsurancePolicy("POL-2024-0842", "customer@segerapay.test", "Etiqa MediShield Plus",
                    "Medical Insurance", new BigDecimal("150000.00"), new BigDecimal("1800.00"), PolicyStatus.ACTIVE,
                    LocalDate.of(2024, 9, 1), LocalDate.of(2027, 8, 31), LocalDate.of(2027, 9, 1),
                    "Self", "Medical and hospitalisation protection for everyday peace of mind.",
                    List.of("Hospital room and board", "Pre- and post-hospitalisation treatment", "Outpatient specialist care")),
            new InsurancePolicy("POL-2025-0617", "customer@segerapay.test", "Etiqa Travel Takaful",
                    "Travel Takaful", new BigDecimal("50000.00"), new BigDecimal("320.00"), PolicyStatus.EXPIRED,
                    LocalDate.of(2025, 2, 10), LocalDate.of(2026, 2, 9), null,
                    "Self", "Single-trip travel protection for medical and journey disruptions.",
                    List.of("Overseas medical expenses", "Travel delay and cancellation", "Lost or delayed baggage")),
            new InsurancePolicy("POL-2026-2044", "weijie.lim@example.test", "Etiqa Essential Life",
                    "Life Insurance", new BigDecimal("100000.00"), new BigDecimal("1200.00"), PolicyStatus.ACTIVE,
                    LocalDate.of(2026, 3, 1), LocalDate.of(2031, 2, 28), LocalDate.of(2027, 3, 1),
                    "Lim Mei Xin", "Five-year life protection plan.", List.of("Death benefit", "Accidental death benefit"))
    )));
    private final AtomicInteger purchaseSequence = new AtomicInteger(3000);

    public List<InsurancePolicy> findByCustomer(String email) {
        return policies.stream().filter(p -> p.customerEmail().equalsIgnoreCase(email)).toList();
    }

    public Optional<InsurancePolicy> findById(String id) {
        return policies.stream().filter(p -> p.id().equalsIgnoreCase(id)).findFirst();
    }

    public List<InsurancePolicy> findPremiumEligibleByCustomer(String email) {
        return findByCustomer(email).stream()
                .filter(p -> p.status() == PolicyStatus.ACTIVE && !p.investmentPlan())
                .toList();
    }

    public long countActiveByCustomer(String email) {
        return findByCustomer(email).stream().filter(p -> p.status() == PolicyStatus.ACTIVE).count();
    }

    public BigDecimal totalActiveCoverageByCustomer(String email) {
        return findByCustomer(email).stream()
                .filter(p -> p.status() == PolicyStatus.ACTIVE && !p.investmentPlan())
                .map(InsurancePolicy::coverageAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized InsurancePolicy recordPremiumPayment(InsurancePolicy policy) {
        LocalDate nextPayment = policy.nextPaymentDate() == null
                ? LocalDate.now().plusYears(1) : policy.nextPaymentDate().plusYears(1);
        InsurancePolicy updated = new InsurancePolicy(policy.id(), policy.customerEmail(), policy.productName(),
                policy.planType(), policy.coverageAmount(), policy.annualContribution(), policy.status(),
                policy.startDate(), policy.endDate(), nextPayment, policy.beneficiary(), policy.description(),
                policy.benefits(), policy.investmentPlan(), policy.investmentValue());
        policies.replaceAll(p -> p.id().equals(policy.id()) ? updated : p);
        return updated;
    }

    public InsurancePolicy purchaseInvestmentPolicy(String customerEmail, ReinvestmentProduct product, BigDecimal amount) {
        String id = "POL-2026-" + purchaseSequence.incrementAndGet();
        InsurancePolicy policy = new InsurancePolicy(id, customerEmail, product.getName(),
                product.getType().getLabel() + " Investment Policy", BigDecimal.ZERO, BigDecimal.ZERO, PolicyStatus.ACTIVE,
                LocalDate.now(), LocalDate.now().plusYears(5), null, "Self", product.getDescription(),
                List.of(product.getExpectedReturn().stripTrailingZeros().toPlainString() + "% expected annual return",
                        product.getRiskLevel().getLabel() + " investment risk", "Funded from SegeraPay eWallet"),
                true, amount);
        policies.add(policy);
        return policy;
    }
}
