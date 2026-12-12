package com.segerapay.policy;

import com.segerapay.wallet.WalletService;
import com.segerapay.wallet.WalletTransaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ReinvestmentService {
    private final WalletService walletService;
    private final PolicyService policyService;
    private final ProductService productService;
    private final List<Reinvestment> reinvestments = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger sequence = new AtomicInteger();

    public ReinvestmentService(WalletService walletService, PolicyService policyService, ProductService productService) {
        this.walletService = walletService;
        this.policyService = policyService;
        this.productService = productService;
    }

    public ReinvestmentSelection validateAndGetSelection(ReinvestmentForm form, String customerEmail) {
        if (form.getType() == ReinvestmentType.PREMIUM_PAYMENT) {
            InsurancePolicy policy = requireOwnedPolicy(form.getPolicyId(), customerEmail);
            requireFunds(form.getAmount(), customerEmail);
            return new ReinvestmentSelection(form.getType(), policy, null, policy.productName());
        }
        if (form.getType() == ReinvestmentType.NEW_POLICY) {
            ReinvestmentProduct product = requireActiveProduct(form.getProductId());
            if (form.getAmount() != null && form.getAmount().compareTo(product.getMinimumAmount()) < 0) {
                throw new IllegalArgumentException("This product requires a minimum investment of RM "
                        + product.getMinimumAmount().toPlainString() + ".");
            }
            requireFunds(form.getAmount(), customerEmail);
            return new ReinvestmentSelection(form.getType(), null, product, product.getName());
        }
        throw new IllegalArgumentException("Please choose a reinvestment purpose.");
    }

    public synchronized Reinvestment complete(ReinvestmentForm form, String customerEmail) {
        ReinvestmentSelection selection = validateAndGetSelection(form, customerEmail);
        String id = "RV-2026-" + String.format("%04d", sequence.incrementAndGet());
        WalletTransaction debit = walletService.debit(customerEmail, form.getAmount(), id,
                selection.type() == ReinvestmentType.PREMIUM_PAYMENT ? "Policy premium payment" : "New policy purchase");
        String targetId;
        if (selection.type() == ReinvestmentType.PREMIUM_PAYMENT) {
            targetId = policyService.recordPremiumPayment(selection.policy()).id();
        } else {
            targetId = policyService.purchaseInvestmentPolicy(customerEmail, selection.product(), form.getAmount()).id();
        }
        Reinvestment reinvestment = new Reinvestment(id, customerEmail, selection.type(), targetId,
                selection.targetName(), form.getAmount(), debit.balanceAfter(), LocalDateTime.now());
        reinvestments.add(reinvestment);
        return reinvestment;
    }

    public List<Reinvestment> findByCustomer(String customerEmail) {
        return reinvestments.stream().filter(r -> r.customerEmail().equalsIgnoreCase(customerEmail))
                .sorted(Comparator.comparing(Reinvestment::createdAt).reversed()).toList();
    }

    public Optional<Reinvestment> findById(String id) {
        return reinvestments.stream().filter(r -> r.id().equalsIgnoreCase(id)).findFirst();
    }

    private InsurancePolicy requireOwnedPolicy(String id, String customerEmail) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Please choose an existing policy.");
        }
        InsurancePolicy policy = policyService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("The selected policy does not exist."));
        if (!policy.customerEmail().equalsIgnoreCase(customerEmail)) {
            throw new IllegalArgumentException("You can only pay premiums for your own policies.");
        }
        if (policy.status() != PolicyStatus.ACTIVE || policy.investmentPlan()) {
            throw new IllegalArgumentException("The selected policy is not eligible for premium payment.");
        }
        return policy;
    }

    private ReinvestmentProduct requireActiveProduct(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Please choose a reinvestment product.");
        }
        ReinvestmentProduct product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("The selected product does not exist."));
        if (!product.isActive()) {
            throw new IllegalArgumentException("The selected product is not active.");
        }
        return product;
    }

    private void requireFunds(BigDecimal amount, String customerEmail) {
        if (amount != null && walletService.getBalance(customerEmail).compareTo(amount) < 0) {
            throw new IllegalArgumentException("The amount exceeds your available eWallet balance.");
        }
    }
}
