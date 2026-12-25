package com.segerapay.policy;

import com.segerapay.wallet.WalletService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class AdvisorService {
    public static final BigDecimal RESERVE = new BigDecimal("1000.00");
    public static final BigDecimal MAXIMUM_RECOMMENDATION = new BigDecimal("3000.00");

    private final WalletService walletService;
    private final ProductService productService;

    public AdvisorService(WalletService walletService, ProductService productService) {
        this.walletService = walletService;
        this.productService = productService;
    }

    public AdvisorRecommendation recommend(String customerEmail) {
        BigDecimal balance = walletService.getBalance(customerEmail);
        BigDecimal idle = balance.subtract(RESERVE).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal amount = idle.min(MAXIMUM_RECOMMENDATION).setScale(2, RoundingMode.HALF_UP);
        InvestmentRisk riskCeiling = balance.compareTo(new BigDecimal("2500.00")) < 0
                ? InvestmentRisk.LOW : InvestmentRisk.MODERATE;
        Optional<ReinvestmentProduct> selected = productService.findActive().stream()
                .filter(p -> p.getRiskLevel().ordinal() <= riskCeiling.ordinal())
                .filter(p -> p.getMinimumAmount().compareTo(amount) <= 0)
                .max(Comparator.comparing(ReinvestmentProduct::getExpectedReturn));
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || selected.isEmpty()) {
            return new AdvisorRecommendation(false, balance, RESERVE, idle, amount, null,
                    BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of());
        }

        ReinvestmentProduct product = selected.get();
        BigDecimal rate = product.getExpectedReturn().divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP);
        BigDecimal annualReturn = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        List<BigDecimal> cash = new ArrayList<>();
        List<BigDecimal> investment = new ArrayList<>();
        BigDecimal projected = amount;
        cash.add(amount);
        investment.add(amount);
        for (int year = 1; year <= 5; year++) {
            projected = projected.multiply(BigDecimal.ONE.add(rate)).setScale(2, RoundingMode.HALF_UP);
            cash.add(amount);
            investment.add(projected);
        }
        return new AdvisorRecommendation(true, balance, RESERVE, idle, amount, product, annualReturn,
                projected.subtract(amount), cash, investment);
    }
}
