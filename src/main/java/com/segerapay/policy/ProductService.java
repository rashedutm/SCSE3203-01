package com.segerapay.policy;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ProductService {
    private final List<ReinvestmentProduct> products = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger sequence = new AtomicInteger();

    public ProductService() {
        addSeed("Amanah Balanced Fund", ProductType.BALANCED, "4.50", "500.00", InvestmentRisk.MODERATE,
                "A diversified mix of Shariah-compliant equities and sukuk for steady long-term growth.", true);
        addSeed("Shariah Growth Opportunities", ProductType.GROWTH, "6.80", "1000.00", InvestmentRisk.HIGH,
                "A growth-focused portfolio of Shariah-compliant Malaysian and global equities.", true);
        addSeed("Sukuk Income Portfolio", ProductType.INCOME, "3.90", "500.00", InvestmentRisk.LOW,
                "An income-oriented portfolio focused on investment-grade sovereign and corporate sukuk.", true);
        addSeed("Legacy Savings Plan", ProductType.MONEY_MARKET, "2.20", "250.00", InvestmentRisk.LOW,
                "A previous short-term savings option retained for existing participants.", false);
    }

    public List<ReinvestmentProduct> findAll() {
        return List.copyOf(products);
    }

    public List<ReinvestmentProduct> findActive() {
        return products.stream().filter(ReinvestmentProduct::isActive).toList();
    }

    public Optional<ReinvestmentProduct> findById(String id) {
        return products.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<ReinvestmentProduct> search(String q, Boolean active) {
        String term = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        return products.stream()
                .filter(p -> term.isEmpty() || p.getId().toLowerCase(Locale.ROOT).contains(term)
                        || p.getName().toLowerCase(Locale.ROOT).contains(term))
                .filter(p -> active == null || p.isActive() == active)
                .toList();
    }

    public ReinvestmentProduct create(ProductForm form) {
        ReinvestmentProduct product = new ReinvestmentProduct(nextId(), form.getName().trim(), form.getType(),
                form.getExpectedReturn(), form.getMinimumAmount(), form.getRiskLevel(), form.getDescription().trim(), true);
        products.add(product);
        return product;
    }

    public void update(ReinvestmentProduct product, ProductForm form) {
        product.setName(form.getName().trim());
        product.setType(form.getType());
        product.setExpectedReturn(form.getExpectedReturn());
        product.setMinimumAmount(form.getMinimumAmount());
        product.setRiskLevel(form.getRiskLevel());
        product.setDescription(form.getDescription().trim());
    }

    public void setActive(ReinvestmentProduct product, boolean active) {
        product.setActive(active);
    }

    private void addSeed(String name, ProductType type, String expectedReturn, String minimumAmount,
                         InvestmentRisk riskLevel, String description, boolean active) {
        products.add(new ReinvestmentProduct(nextId(), name, type, new BigDecimal(expectedReturn),
                new BigDecimal(minimumAmount), riskLevel, description, active));
    }

    private String nextId() {
        return "PRD-" + String.format("%03d", sequence.incrementAndGet());
    }
}
