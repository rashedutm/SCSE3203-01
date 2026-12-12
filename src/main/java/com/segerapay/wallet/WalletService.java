package com.segerapay.wallet;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class WalletService {
    public static final BigDecimal OPENING_BALANCE = new BigDecimal("4970.00");

    private final Map<String, BigDecimal> balances = new ConcurrentHashMap<>();
    private final List<WalletTransaction> transactions = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger sequence = new AtomicInteger();

    public BigDecimal getBalance(String customerEmail) {
        return balances.getOrDefault(key(customerEmail), OPENING_BALANCE);
    }

    public synchronized WalletTransaction debit(String customerEmail, BigDecimal amount, String reference, String description) {
        requirePositive(amount);
        String key = key(customerEmail);
        BigDecimal balance = getBalance(customerEmail);
        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient eWallet balance.");
        }
        return record(key, customerEmail, "DEBIT", description, reference, amount.negate(), balance.subtract(amount));
    }

    public synchronized WalletTransaction credit(String customerEmail, BigDecimal amount, String reference, String description) {
        requirePositive(amount);
        String key = key(customerEmail);
        BigDecimal balance = getBalance(customerEmail);
        return record(key, customerEmail, "CREDIT", description, reference, amount, balance.add(amount));
    }

    public List<WalletTransaction> findByCustomer(String customerEmail) {
        return transactions.stream()
                .filter(t -> t.customerEmail().equalsIgnoreCase(customerEmail))
                .sorted(Comparator.comparing(WalletTransaction::createdAt).reversed())
                .toList();
    }

    private WalletTransaction record(String key, String customerEmail, String type, String description,
                                     String reference, BigDecimal amount, BigDecimal balanceAfter) {
        balances.put(key, balanceAfter);
        WalletTransaction transaction = new WalletTransaction("WT-" + String.format("%06d", sequence.incrementAndGet()),
                customerEmail, type, description, reference, amount, balanceAfter, LocalDateTime.now());
        transactions.add(transaction);
        return transaction;
    }

    private String key(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    private void requirePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Wallet amount must be greater than zero.");
        }
    }
}
