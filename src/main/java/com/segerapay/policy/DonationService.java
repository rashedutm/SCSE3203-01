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
public class DonationService {
    private final CharityService charityService;
    private final WalletService walletService;
    private final List<Donation> donations = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger sequence = new AtomicInteger();

    public DonationService(CharityService charityService, WalletService walletService) {
        this.charityService = charityService;
        this.walletService = walletService;
    }

    public Charity validateAndGetCharity(DonationForm form, String customerEmail) {
        Charity charity = charityService.findById(form.getCharityId() == null ? "" : form.getCharityId())
                .orElseThrow(() -> new IllegalArgumentException("The selected charity does not exist."));
        if (!charity.isActive()) {
            throw new IllegalArgumentException("The selected charity is not currently approved for donations.");
        }
        BigDecimal amount = form.getAmount();
        if (amount != null && walletService.getBalance(customerEmail).compareTo(amount) < 0) {
            throw new IllegalArgumentException("The donation exceeds your available eWallet balance.");
        }
        return charity;
    }

    public synchronized Donation complete(DonationForm form, String customerEmail, String customerName) {
        Charity charity = validateAndGetCharity(form, customerEmail);
        String receipt = "DN-2026-" + String.format("%04d", sequence.incrementAndGet());
        WalletTransaction debit = walletService.debit(customerEmail, form.getAmount(), receipt,
                "Donation to " + charity.getName());
        Donation donation = new Donation(receipt, customerEmail, customerName, charity.getId(), charity.getName(),
                charity.getRegistrationNumber(), form.getAmount(), debit.balanceAfter(), LocalDateTime.now());
        donations.add(donation);
        return donation;
    }

    public List<Donation> findByCustomer(String customerEmail) {
        return donations.stream().filter(d -> d.donorEmail().equalsIgnoreCase(customerEmail))
                .sorted(Comparator.comparing(Donation::donatedAt).reversed()).toList();
    }

    public Optional<Donation> findByReceipt(String receiptNumber) {
        return donations.stream().filter(d -> d.receiptNumber().equalsIgnoreCase(receiptNumber)).findFirst();
    }
}
