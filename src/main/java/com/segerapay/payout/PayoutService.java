package com.segerapay.payout;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Payout Management + Approval & Disbursement logic.
 * PHASE 1: data lives in memory (resets on restart) so the demo is clickable.
 * PHASE 2: swap the List for a PayoutRepository (Spring Data JPA) and add @Transactional to approve().
 */
@Service
public class PayoutService {

    private final FraudRiskService fraudRiskService;
    private final WalletLedgerStub walletLedger;
    private final List<Payout> payouts = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger sequence = new AtomicInteger(1000);

    private final List<DemoCustomer> customers = List.of(
            new DemoCustomer("Nur Aisyah Ahmad", "customer@segerapay.test", "MTR-2025-018342", "Motor Comprehensive", new BigDecimal("60000"), 240),
            new DemoCustomer("Lim Wei Jie", "weijie.lim@example.test", "MED-2024-552190", "Medical Card Plus", new BigDecimal("150000"), 400),
            new DemoCustomer("Siti Hajar Ismail", "sitihajar@example.test", "LIF-2023-771045", "Family Takaful Life", new BigDecimal("30000"), 3),
            new DemoCustomer("Arjun Nair", "arjun.nair@example.test", "TRV-2026-004418", "Travel Protect", new BigDecimal("5000"), 120),
            new DemoCustomer("Nurul Izzah Rahim", "nurul.izzah@example.test", "HOM-2022-319877", "HomeCover", new BigDecimal("250000"), 30),
            new DemoCustomer("Daniel Wong", "daniel.wong@example.test", "MTR-2026-092615", "Motor Third Party", new BigDecimal("20000"), 5)
    );

    public PayoutService(FraudRiskService fraudRiskService, WalletLedgerStub walletLedger) {
        this.fraudRiskService = fraudRiskService;
        this.walletLedger = walletLedger;
        seed();
    }

    // ------------------------------------------------------------------ queries

    public List<DemoCustomer> getCustomers() { return customers; }

    public Optional<DemoCustomer> findCustomer(String email) {
        return customers.stream().filter(c -> c.email().equalsIgnoreCase(email)).findFirst();
    }

    public List<Payout> findAll() {
        return payouts.stream().sorted(Comparator.comparing(Payout::getCreatedAt).reversed()).toList();
    }

    public Optional<Payout> findById(String id) {
        return payouts.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<Payout> search(String q, PayoutType type, PayoutStatus status, LocalDate from, LocalDate to) {
        String term = q == null ? "" : q.trim().toLowerCase();
        return findAll().stream()
                .filter(p -> term.isEmpty()
                        || p.getId().toLowerCase().contains(term)
                        || p.getCustomer().name().toLowerCase().contains(term)
                        || p.getCustomer().policyNo().toLowerCase().contains(term))
                .filter(p -> type == null || p.getType() == type)
                .filter(p -> status == null || p.getStatus() == status)
                .filter(p -> from == null || !p.getCreatedAt().toLocalDate().isBefore(from))
                .filter(p -> to == null || !p.getCreatedAt().toLocalDate().isAfter(to))
                .toList();
    }

    public List<Payout> findByCustomer(String email) {
        return findAll().stream().filter(p -> p.getCustomer().email().equalsIgnoreCase(email)).toList();
    }

    public List<Payout> approvalQueue() {
        return payouts.stream()
                .filter(p -> p.getStatus() == PayoutStatus.PENDING_APPROVAL)
                .sorted(Comparator.comparing(Payout::getRiskScore).reversed().thenComparing(Payout::getCreatedAt))
                .toList();
    }

    public List<Payout> flagged() {
        return findAll().stream().filter(p -> p.getRiskLevel() != RiskLevel.LOW).toList();
    }

    public long count(PayoutStatus status) {
        return payouts.stream().filter(p -> p.getStatus() == status).count();
    }

    public long count(RiskLevel level) {
        return payouts.stream().filter(p -> p.getRiskLevel() == level).count();
    }

    public BigDecimal totalAmount(PayoutStatus status) {
        return payouts.stream().filter(p -> p.getStatus() == status)
                .map(Payout::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<String, BigDecimal> totalsByType() {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (PayoutType t : PayoutType.values()) {
            totals.put(t.getLabel(), payouts.stream().filter(p -> p.getType() == t)
                    .map(Payout::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        return totals;
    }

    public Map<String, Long> countsByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (PayoutStatus s : PayoutStatus.values()) counts.put(s.getLabel(), count(s));
        return counts;
    }

    /** How many payouts each fraud rule flagged (for the Fraud Alerts bar chart). */
    public Map<String, Long> countsByRule() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (RiskRule rule : fraudRiskService.getRules()) {
            counts.put(rule.getName(), payouts.stream()
                    .filter(p -> p.getRiskReasons().stream().anyMatch(r -> r.startsWith(rule.getName())))
                    .count());
        }
        return counts;
    }

    // ------------------------------------------------------------------ commands

    /** Claims officer creates a payout -> risk scored -> approval queue (or auto-approved). */
    public Payout createByOfficer(PayoutForm form, String officerName) {
        Payout p = newPayout(form, "Claims officer", officerName);
        p.setStatus(PayoutStatus.PENDING_APPROVAL);
        fraudRiskService.assess(p, payouts);
        payouts.add(p);
        if (fraudRiskService.canAutoApprove(p)) {
            credit(p, "System (auto-approved)", "Low risk and below the auto-approval limit");
        }
        return p;
    }

    /** Customer submits a claim from their account -> waits for officer review. */
    public Payout submitByCustomer(PayoutForm form, String customerName) {
        Payout p = newPayout(form, "Customer claim", customerName);
        p.setStatus(PayoutStatus.SUBMITTED);
        fraudRiskService.assess(p, payouts);
        payouts.add(p);
        return p;
    }

    public void update(Payout p, PayoutForm form) {
        requireEditable(p);
        findCustomer(form.getCustomerEmail()).ifPresent(p::setCustomer);
        p.setType(form.getType());
        p.setAmount(form.getAmount());
        p.setRemarks(form.getRemarks());
        fraudRiskService.assess(p, payouts);
    }

    /** Officer checks a customer claim and sends it to finance. */
    public void forwardForApproval(Payout p) {
        if (p.getStatus() != PayoutStatus.SUBMITTED) throw new IllegalStateException("Only submitted claims can be forwarded.");
        p.setStatus(PayoutStatus.PENDING_APPROVAL);
        fraudRiskService.assess(p, payouts);
    }

    public void cancel(Payout p) {
        requireEditable(p);
        p.setStatus(PayoutStatus.CANCELLED);
    }

    /** Maker-checker: whoever created the payout cannot approve it. Phase 2: @Transactional. */
    public void approve(Payout p, String approverName, String remarks) {
        requirePending(p);
        if (p.getCreatedBy().equals(approverName)) {
            throw new IllegalStateException("Maker-checker rule: you created this payout, so you cannot approve it.");
        }
        credit(p, approverName, remarks);
    }

    public void reject(Payout p, String approverName, String remarks) {
        requirePending(p);
        if (remarks == null || remarks.isBlank()) throw new IllegalStateException("Please give a reason for rejecting.");
        p.setStatus(PayoutStatus.REJECTED);
        p.setDecisionBy(approverName);
        p.setDecisionAt(LocalDateTime.now());
        p.setDecisionRemarks(remarks);
    }

    // ------------------------------------------------------------------ helpers

    private void credit(Payout p, String by, String remarks) {
        walletLedger.credit(p.getCustomer().email(), p.getAmount(), p.getId());
        p.setStatus(PayoutStatus.CREDITED);
        p.setDecisionBy(by);
        p.setDecisionAt(LocalDateTime.now());
        p.setDecisionRemarks(remarks);
    }

    private Payout newPayout(PayoutForm form, String source, String createdBy) {
        Payout p = new Payout();
        p.setId("PO-2026-" + sequence.incrementAndGet());
        p.setCustomer(findCustomer(form.getCustomerEmail()).orElseThrow(() -> new IllegalArgumentException("Unknown customer")));
        p.setType(form.getType());
        p.setAmount(form.getAmount());
        p.setRemarks(form.getRemarks());
        p.setSource(source);
        p.setCreatedBy(createdBy);
        p.setCreatedAt(LocalDateTime.now());
        return p;
    }

    private void requireEditable(Payout p) {
        if (!p.getStatus().isEditable()) throw new IllegalStateException("This payout is already " + p.getStatus().getLabel().toLowerCase() + ".");
    }

    private void requirePending(Payout p) {
        if (p.getStatus() != PayoutStatus.PENDING_APPROVAL) throw new IllegalStateException("Only pending payouts can be approved or rejected.");
    }

    // ------------------------------------------------------------------ dummy data

    private void seed() {
        String officer = "Farid Hakim";
        String finance = "Chong Kar Wai";
        add(0, PayoutType.CLAIM, "4850.00", PayoutStatus.CREDITED, 41, officer, finance, "Windscreen and bumper repair, workshop invoice attached");
        add(0, PayoutType.CASHBACK, "120.00", PayoutStatus.CREDITED, 30, officer, "System (auto-approved)", "No-claim cashback");
        add(1, PayoutType.CLAIM, "1260.00", PayoutStatus.CREDITED, 26, officer, finance, "Outpatient specialist visit");
        add(1, PayoutType.CLAIM, "980.00", PayoutStatus.CREDITED, 15, officer, finance, "Follow-up treatment");
        add(1, PayoutType.CLAIM, "8900.00", PayoutStatus.PENDING_APPROVAL, 2, officer, null, "Day surgery, hospital bill attached");
        add(2, PayoutType.CLAIM, "45000.00", PayoutStatus.PENDING_APPROVAL, 1, officer, null, "Death benefit claim");
        add(3, PayoutType.REFUND, "185.00", PayoutStatus.CREDITED, 20, officer, "System (auto-approved)", "Trip cancelled, premium refund");
        add(3, PayoutType.CLAIM, "3200.00", PayoutStatus.REJECTED, 12, officer, finance, "Lost baggage claim");
        add(4, PayoutType.TAKAFUL_SURPLUS, "640.00", PayoutStatus.PENDING_APPROVAL, 3, officer, null, "Annual takaful surplus distribution");
        add(4, PayoutType.POLICY_SURRENDER, "18250.00", PayoutStatus.CREDITED, 35, officer, finance, "Customer requested surrender");
        add(5, PayoutType.CLAIM, "26500.00", PayoutStatus.PENDING_APPROVAL, 0, officer, null, "Total loss after accident");
        add(0, PayoutType.CLAIM, "2300.00", PayoutStatus.SUBMITTED, 0, "Nur Aisyah Ahmad", null, "Side mirror and door repair");
        add(4, PayoutType.CLAIM, "12400.00", PayoutStatus.CANCELLED, 48, officer, null, "Duplicate entry");

        // Score each seeded payout against the payouts that came before it.
        List<Payout> sorted = payouts.stream().sorted(Comparator.comparing(Payout::getCreatedAt)).toList();
        for (int i = 0; i < sorted.size(); i++) {
            fraudRiskService.assess(sorted.get(i), sorted.subList(0, i));
        }
        payouts.stream().filter(p -> p.getStatus() == PayoutStatus.REJECTED).forEach(p ->
                p.setDecisionRemarks("Baggage report from airline not provided"));
    }

    private void add(int customer, PayoutType type, String amount, PayoutStatus status, int daysAgo,
                     String createdBy, String decisionBy, String remarks) {
        Payout p = new Payout();
        p.setId("PO-2026-" + sequence.incrementAndGet());
        p.setCustomer(customers.get(customer));
        p.setType(type);
        p.setAmount(new BigDecimal(amount));
        p.setStatus(status);
        p.setRemarks(remarks);
        p.setSource(createdBy.equals(customers.get(customer).name()) ? "Customer claim" : "Claims officer");
        p.setCreatedBy(createdBy);
        p.setCreatedAt(LocalDateTime.now().minusDays(daysAgo).minusHours(customer + 1L));
        if (decisionBy != null) {
            p.setDecisionBy(decisionBy);
            p.setDecisionAt(p.getCreatedAt().plusHours(5));
            p.setDecisionRemarks(decisionBy.startsWith("System") ? "Low risk and below the auto-approval limit" : "Documents verified");
        }
        payouts.add(p);
    }
}
