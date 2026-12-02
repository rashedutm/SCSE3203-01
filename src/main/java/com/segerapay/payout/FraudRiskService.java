package com.segerapay.payout;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Fraud and Risk Detection Module (proposal 6.2.3).
 * Adds up the points of every rule a payout breaks, then maps the score to Low / Medium / High.
 * Rules are kept in memory for Phase 1; Phase 2 stores them in a risk_rule table.
 */
@Service
public class FraudRiskService {

    private final List<RiskRule> rules = new ArrayList<>(List.of(
            new RiskRule("R1", "Unusually large amount",
                    "Amount is more than {t}x the customer's average payout", "x average", 3, 40),
            new RiskRule("R2", "Frequent claims",
                    "{t} or more payouts for the same customer in the last 30 days", "payouts", 3, 30),
            new RiskRule("R3", "Recent bank change",
                    "Bank account changed in the last {t} days", "days", 7, 35),
            new RiskRule("R4", "Exceeds policy coverage",
                    "Amount is higher than the policy's coverage", "", 0, 60),
            new RiskRule("R5", "Large absolute amount",
                    "Amount is RM {t} or more", "RM", 20000, 25)
    ));

    private int mediumFrom = 30;
    private int highFrom = 60;
    private BigDecimal autoApproveLimit = new BigDecimal("200.00");

    /** Scores the payout and writes riskScore, riskLevel and riskReasons onto it. */
    public void assess(Payout payout, List<Payout> history) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        BigDecimal amount = payout.getAmount();
        DemoCustomer customer = payout.getCustomer();

        List<Payout> sameCustomer = history.stream()
                .filter(p -> p != payout && p.getCustomer().email().equals(customer.email()))
                .toList();

        for (RiskRule rule : rules) {
            if (!rule.isEnabled()) continue;
            boolean hit = switch (rule.getCode()) {
                case "R1" -> {
                    if (sameCustomer.isEmpty()) yield false;
                    BigDecimal avg = sameCustomer.stream().map(Payout::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(sameCustomer.size()), 2, RoundingMode.HALF_UP);
                    yield amount.compareTo(avg.multiply(BigDecimal.valueOf(rule.getThreshold()))) > 0;
                }
                case "R2" -> {
                    LocalDateTime since = payout.getCreatedAt().minusDays(30);
                    long recent = sameCustomer.stream().filter(p -> p.getCreatedAt().isAfter(since)).count() + 1;
                    yield recent >= rule.getThreshold();
                }
                case "R3" -> customer.bankChangedDaysAgo() <= rule.getThreshold();
                case "R4" -> amount.compareTo(customer.coverage()) > 0;
                case "R5" -> amount.compareTo(BigDecimal.valueOf(rule.getThreshold())) >= 0;
                default -> false;
            };
            if (hit) {
                score += rule.getPoints();
                reasons.add(rule.getName() + ": " + describe(rule));
            }
        }

        payout.setRiskScore(score);
        payout.setRiskReasons(reasons);
        payout.setRiskLevel(score >= highFrom ? RiskLevel.HIGH : score >= mediumFrom ? RiskLevel.MEDIUM : RiskLevel.LOW);
    }

    /** Low-risk payouts at or below the limit are approved automatically (proposal 6.2.2). */
    public boolean canAutoApprove(Payout payout) {
        return payout.getRiskLevel() == RiskLevel.LOW && payout.getAmount().compareTo(autoApproveLimit) <= 0;
    }

    public String describe(RiskRule rule) {
        String t = rule.getThreshold() == Math.rint(rule.getThreshold())
                ? String.format("%,d", (long) rule.getThreshold())
                : String.valueOf(rule.getThreshold());
        return rule.getDescription().replace("{t}", t);
    }

    public List<RiskRule> getRules() { return rules; }
    public int getMediumFrom() { return mediumFrom; }
    public void setMediumFrom(int mediumFrom) { this.mediumFrom = mediumFrom; }
    public int getHighFrom() { return highFrom; }
    public void setHighFrom(int highFrom) { this.highFrom = highFrom; }
    public BigDecimal getAutoApproveLimit() { return autoApproveLimit; }
    public void setAutoApproveLimit(BigDecimal autoApproveLimit) { this.autoApproveLimit = autoApproveLimit; }
}
