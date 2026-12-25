package com.segerapay.wallet;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class WalletService {
    private static final String DEMO_CUSTOMER = "customer@segerapay.test";

    private final NotificationService notificationService;
    private final Map<String, BigDecimal> balances = new HashMap<>();
    private final Map<String, List<WalletTransaction>> transactions = new HashMap<>();
    private final Map<String, List<BankAccount>> bankAccounts = new HashMap<>();
    private final List<WithdrawalRequest> withdrawalRequests = new ArrayList<>();
    private final AtomicInteger transactionSequence = new AtomicInteger(1);
    private final AtomicInteger accountSequence = new AtomicInteger(1);
    private final AtomicInteger withdrawalSequence = new AtomicInteger(1);

    public WalletService(NotificationService notificationService) {
        this.notificationService = notificationService;
        seed();
    }

    public synchronized BigDecimal getBalance(String email) {
        return balances.getOrDefault(key(email), BigDecimal.ZERO);
    }

    public synchronized List<WalletTransaction> getHistory(String email, TransactionType type) {
        return transactions.getOrDefault(key(email), List.of()).stream()
                .filter(transaction -> type == null || transaction.type() == type)
                .sorted(Comparator.comparing(WalletTransaction::date).reversed())
                .toList();
    }

    public synchronized BigDecimal getTotalWalletCredits() {
        return transactions.values().stream()
                .flatMap(List::stream)
                .filter(transaction -> transaction.type() == TransactionType.CREDIT)
                .map(WalletTransaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public synchronized void credit(String email, BigDecimal amount, String reference) {
        if (amount.signum() <= 0) throw new IllegalArgumentException("Credit amount must be positive.");
        String userKey = key(email);
        BigDecimal balance = getBalance(email).add(amount);
        balances.put(userKey, balance);
        addTransaction(email, "Payout " + reference + " credited", reference, amount, balance,
                TransactionType.CREDIT, LocalDateTime.now());
        notificationService.add(email, "Payout " + reference + " credited RM "
                + amount.setScale(2).toPlainString() + ".");
    }

    /** Credit with a custom description. Used by the Policy & Reinvestment module. */
    public synchronized WalletTransaction credit(String email, BigDecimal amount, String reference, String description) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Credit amount must be positive.");
        BigDecimal balance = getBalance(email).add(amount);
        balances.put(key(email), balance);
        return addTransaction(email, blankToDefault(description, "Credit " + reference), reference, amount, balance,
                TransactionType.CREDIT, LocalDateTime.now());
    }

    /** Debit for a reinvestment or donation (Arnob's module). Fails if the balance is too low. */
    public synchronized WalletTransaction debit(String email, BigDecimal amount, String reference, String description) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Wallet amount must be greater than zero.");
        BigDecimal balance = getBalance(email);
        if (balance.compareTo(amount) < 0) throw new IllegalStateException("Insufficient eWallet balance.");
        BigDecimal newBalance = balance.subtract(amount);
        balances.put(key(email), newBalance);
        WalletTransaction tx = addTransaction(email, blankToDefault(description, "Debit " + reference), reference, amount,
                newBalance, TransactionType.DEBIT, LocalDateTime.now());
        notificationService.add(email, blankToDefault(description, "Wallet debit") + " " + reference + ": RM "
                + amount.setScale(2).toPlainString() + " deducted from your wallet.");
        return tx;
    }

    public synchronized List<BankAccount> getBankAccounts(String email) {
        return List.copyOf(bankAccounts.getOrDefault(key(email), List.of()));
    }

    public synchronized void addBankAccount(String email, BankAccountForm form) {
        String userKey = key(email);
        List<BankAccount> accounts = bankAccounts.computeIfAbsent(userKey, ignored -> new ArrayList<>());
        boolean duplicate = accounts.stream().anyMatch(account ->
                account.bankName().equalsIgnoreCase(form.getBankName())
                        && account.accountNumber().equals(form.getAccountNumber()));
        if (duplicate) throw new IllegalArgumentException("That bank account is already linked.");
        accounts.add(new BankAccount("BA-" + accountSequence.getAndIncrement(),
                form.getBankName(), form.getAccountNumber(), form.getHolderName()));
    }

    public synchronized boolean removeBankAccount(String email, String accountId) {
        List<BankAccount> accounts = bankAccounts.get(key(email));
        return accounts != null && accounts.removeIf(account -> account.id().equals(accountId));
    }

    public synchronized Optional<BankAccount> findBankAccount(String email, String accountId) {
        return bankAccounts.getOrDefault(key(email), List.of()).stream()
                .filter(account -> account.id().equals(accountId))
                .findFirst();
    }

    public synchronized WithdrawalRequest createWithdrawal(String email, String customerName,
                                                           String accountId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Enter a withdrawal amount greater than zero.");
        }
        BankAccount account = findBankAccount(email, accountId)
                .orElseThrow(() -> new IllegalArgumentException("Choose one of your linked bank accounts."));
        BigDecimal balance = getBalance(email);
        if (amount.compareTo(balance) > 0) {
            throw new IllegalArgumentException("The withdrawal amount cannot exceed your wallet balance.");
        }

        BigDecimal newBalance = balance.subtract(amount);
        balances.put(key(email), newBalance);
        String id = "WD-2026-" + String.format("%03d", withdrawalSequence.getAndIncrement());
        WithdrawalRequest request = new WithdrawalRequest(id, customerName, email, account, amount,
                WithdrawalStatus.PENDING, "Awaiting finance review", LocalDateTime.now());
        withdrawalRequests.add(request);
        addTransaction(email, "Withdrawal request " + id, id, amount, newBalance,
                TransactionType.DEBIT, LocalDateTime.now());
        notificationService.add(email, "Withdrawal request " + id + " submitted for finance review.");
        notificationService.add("finance@segerapay.test",
                "Withdrawal request " + id + " from " + customerName + " is awaiting review.");
        return request;
    }

    public synchronized List<WithdrawalRequest> getWithdrawalRequests() {
        return withdrawalRequests.stream()
                .sorted(Comparator.comparing(WithdrawalRequest::createdAt).reversed())
                .toList();
    }

    public synchronized long countPendingWithdrawals() {
        return withdrawalRequests.stream()
                .filter(request -> request.status() == WithdrawalStatus.PENDING)
                .count();
    }

    public synchronized Optional<WithdrawalRequest> findWithdrawal(String id) {
        return withdrawalRequests.stream().filter(request -> request.id().equals(id)).findFirst();
    }

    public synchronized WithdrawalRequest processWithdrawal(String id, String remarks) {
        int index = findPendingWithdrawalIndex(id);
        WithdrawalRequest request = withdrawalRequests.get(index);
        WithdrawalRequest decided = request.withDecision(WithdrawalStatus.PROCESSED,
                blankToDefault(remarks, "Processed by Finance"));
        withdrawalRequests.set(index, decided);
        notificationService.add(request.customerEmail(), "Withdrawal request " + id + " was processed.");
        return decided;
    }

    public synchronized WithdrawalRequest rejectWithdrawal(String id, String remarks) {
        if (remarks == null || remarks.isBlank()) {
            throw new IllegalArgumentException("Please provide a reason for rejecting this request.");
        }
        int index = findPendingWithdrawalIndex(id);
        WithdrawalRequest request = withdrawalRequests.get(index);
        BigDecimal newBalance = getBalance(request.customerEmail()).add(request.amount());
        balances.put(key(request.customerEmail()), newBalance);
        addTransaction(request.customerEmail(), "Refund for rejected withdrawal " + id, id,
                request.amount(), newBalance, TransactionType.CREDIT, LocalDateTime.now());
        WithdrawalRequest decided = request.withDecision(WithdrawalStatus.REJECTED, remarks.trim());
        withdrawalRequests.set(index, decided);
        notificationService.add(request.customerEmail(), "Withdrawal request " + id
                + " was rejected. RM " + request.amount().setScale(2).toPlainString() + " has been returned to your wallet.");
        return decided;
    }

    private int findPendingWithdrawalIndex(String id) {
        for (int i = 0; i < withdrawalRequests.size(); i++) {
            WithdrawalRequest request = withdrawalRequests.get(i);
            if (request.id().equals(id) && request.status() == WithdrawalStatus.PENDING) return i;
        }
        throw new IllegalArgumentException("This withdrawal request is no longer pending.");
    }

    private WalletTransaction addTransaction(String email, String description, String reference, BigDecimal amount,
                                             BigDecimal balance, TransactionType type, LocalDateTime date) {
        WalletTransaction transaction = new WalletTransaction("TX-" + transactionSequence.getAndIncrement(), date,
                description, reference, amount, balance, type);
        transactions.computeIfAbsent(key(email), ignored -> new ArrayList<>()).add(transaction);
        return transaction;
    }

    private void seed() {
        seedCredit(DEMO_CUSTOMER, "PO-2026-1001", "4,850.00", 1);
        seedCredit(DEMO_CUSTOMER, "PO-2026-1002", "120.00", 3);
        seedCredit("weijie.lim@example.test", "PO-2026-1003", "1,260.00", 2);
        seedCredit("weijie.lim@example.test", "PO-2026-1004", "980.00", 5);
        seedCredit("arjun.nair@example.test", "PO-2026-1007", "185.00", 4);
        seedCredit("nurul.izzah@example.test", "PO-2026-1010", "18,250.00", 6);

        bankAccounts.put(DEMO_CUSTOMER, new ArrayList<>(List.of(
                new BankAccount("BA-" + accountSequence.getAndIncrement(), "Maybank", "123456789012", "Nur Aisyah Ahmad"),
                new BankAccount("BA-" + accountSequence.getAndIncrement(), "CIMB Bank", "987654321098", "Nur Aisyah Ahmad")
        )));

        BankAccount sampleAccount = new BankAccount("BA-DEMO", "Maybank", "123456780001", "Demo Customer");
        withdrawalRequests.add(new WithdrawalRequest("WD-2026-001", "Nur Aisyah Ahmad",
                DEMO_CUSTOMER, sampleAccount, new BigDecimal("500.00"), WithdrawalStatus.PENDING,
                "Awaiting finance review", LocalDateTime.now().minusHours(2)));
        withdrawalRequests.add(new WithdrawalRequest("WD-2026-002", "Lim Wei Jie",
                "weijie.lim@example.test", sampleAccount, new BigDecimal("320.00"), WithdrawalStatus.PENDING,
                "Awaiting finance review", LocalDateTime.now().minusHours(4)));
        withdrawalRequests.add(new WithdrawalRequest("WD-2026-003", "Siti Hajar Ismail",
                "sitihajar@example.test", sampleAccount, new BigDecimal("800.00"), WithdrawalStatus.PENDING,
                "Awaiting finance review", LocalDateTime.now().minusHours(6)));
        withdrawalRequests.add(new WithdrawalRequest("WD-2026-004", "Arjun Nair",
                "arjun.nair@example.test", sampleAccount, new BigDecimal("150.00"), WithdrawalStatus.PENDING,
                "Awaiting finance review", LocalDateTime.now().minusHours(8)));
        withdrawalSequence.set(5);
    }

    private void seedCredit(String email, String reference, String amount, int daysAgo) {
        BigDecimal value = new BigDecimal(amount.replace(",", ""));
        BigDecimal balance = getBalance(email).add(value);
        balances.put(key(email), balance);
        addTransaction(email, "Payout " + reference + " credited", reference, value, balance,
                TransactionType.CREDIT, LocalDateTime.now().minusDays(daysAgo));
        notificationService.add(email, "Payout " + reference + " credited RM " + value.toPlainString() + ".");
    }

    private String key(String email) {
        return email.toLowerCase();
    }

    private String blankToDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
