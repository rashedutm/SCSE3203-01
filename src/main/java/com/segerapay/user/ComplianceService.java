package com.segerapay.user;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ComplianceService {

    public record ReconciliationSummary(
            BigDecimal approvedPayouts,
            BigDecimal walletCredits,
            BigDecimal walletWithdrawals,
            BigDecimal processedRequests
    ) {}

    public record ReconciliationException(
            String id,
            String referenceId,
            String type,
            BigDecimal expectedAmount,
            BigDecimal recordedAmount,
            String issue,
            String status
    ) {}

    public record AuditEntry(
            String id,
            LocalDateTime timestamp,
            String userEmail,
            String role,
            String action,
            String details,
            String ipAddress
    ) {}

    public record BnmReport(
            String period,
            BigDecimal totalPayoutsCredited,
            BigDecimal totalWithdrawals,
            int activeEWallets,
            int verifiedEkycUsers,
            int flaggedHighRiskTransactions,
            BigDecimal unclaimedFunds,
            List<String> monthLabels,
            List<BigDecimal> monthlyPayouts,
            List<BigDecimal> monthlyWithdrawals
    ) {}

    private final ReconciliationSummary reconciliationSummary =
            new ReconciliationSummary(
                    new BigDecimal("485750.00"),
                    new BigDecimal("482900.00"),
                    new BigDecimal("176450.00"),
                    new BigDecimal("178200.00")
            );

    private final List<ReconciliationException> reconciliationExceptions =
            new ArrayList<>(List.of(
                    new ReconciliationException("REC-001", "PO-2026-1004", "Missing wallet credit",
                            new BigDecimal("18500.00"), new BigDecimal("0.00"),
                            "Approved payout with no matching wallet credit", "Open"),
                    new ReconciliationException("REC-002", "PO-2026-1011", "Amount mismatch",
                            new BigDecimal("7200.00"), new BigDecimal("7000.00"),
                            "Wallet credit differs from the approved payout amount", "Open"),
                    new ReconciliationException("REC-003", "WD-2026-0442", "Withdrawal timing",
                            new BigDecimal("12500.00"), new BigDecimal("12500.00"),
                            "Withdrawal request processed after the settlement batch closed", "Resolved"),
                    new ReconciliationException("REC-004", "PO-2026-1028", "Duplicate credit",
                            new BigDecimal("4800.00"), new BigDecimal("9600.00"),
                            "The payout appears to have generated two wallet credits", "Open")
            ));

    private final List<AuditEntry> auditEntries = new ArrayList<>(List.of(
            new AuditEntry("AUD-2026-0011", LocalDateTime.of(2026, 12, 24, 16, 42),
                    "aisyah@segerapay.test", "Customer", "OTP_VERIFIED",
                    "One-time password verification completed", "192.168.1.21"),
            new AuditEntry("AUD-2026-0010", LocalDateTime.of(2026, 12, 24, 15, 18),
                    "admin@segerapay.test", "Administrator", "USER_ROLE_UPDATED",
                    "Updated faridah.amin@segerapay.test role to Finance Officer", "192.168.1.10"),
            new AuditEntry("AUD-2026-0009", LocalDateTime.of(2026, 12, 24, 14, 5),
                    "finance@segerapay.test", "Finance Officer", "PAYOUT_APPROVED",
                    "Approved payout PO-2026-1034 for RM 24,500.00", "10.20.4.18"),
            new AuditEntry("AUD-2026-0008", LocalDateTime.of(2026, 12, 24, 11, 27),
                    "admin@segerapay.test", "Administrator", "EKYC_APPROVED",
                    "Verified eKYC submission EKYC003", "192.168.1.10"),
            new AuditEntry("AUD-2026-0007", LocalDateTime.of(2026, 12, 23, 17, 36),
                    "claims@segerapay.test", "Claims Officer", "PAYOUT_APPROVED",
                    "Forwarded payout PO-2026-1028 for finance approval", "10.20.3.12"),
            new AuditEntry("AUD-2026-0006", LocalDateTime.of(2026, 12, 23, 16, 14),
                    "finance@segerapay.test", "Finance Officer", "WITHDRAWAL_PROCESSED",
                    "Processed withdrawal WD-2026-0442 for RM 12,500.00", "10.20.4.18"),
            new AuditEntry("AUD-2026-0005", LocalDateTime.of(2026, 12, 22, 10, 3),
                    "aisha.kamal@segerapay.test", "Customer", "LOGIN",
                    "Successful login from web application", "103.18.44.27"),
            new AuditEntry("AUD-2026-0004", LocalDateTime.of(2026, 12, 21, 9, 48),
                    "claims@segerapay.test", "Claims Officer", "EKYC_APPROVED",
                    "Verified customer identity for EKYC002", "10.20.3.12"),
            new AuditEntry("AUD-2026-0003", LocalDateTime.of(2026, 12, 20, 18, 22),
                    "lim.wei@segerapay.test", "Customer", "OTP_VERIFIED",
                    "One-time password verification completed", "175.136.9.62"),
            new AuditEntry("AUD-2026-0002", LocalDateTime.of(2026, 12, 19, 13, 55),
                    "admin@segerapay.test", "Administrator", "LOGIN",
                    "Successful administrator login", "192.168.1.10"),
            new AuditEntry("AUD-2026-0001", LocalDateTime.of(2026, 12, 18, 12, 10),
                    "faridah.amin@segerapay.test", "Claims Officer", "PAYOUT_APPROVED",
                    "Approved payout PO-2026-0998 for RM 8,750.00", "10.20.3.15")
    ));

    private final List<BnmReport> bnmReports = List.of(
            new BnmReport("Q4 2026 (Oct–Dec)",
                    new BigDecimal("485750.00"), new BigDecimal("176450.00"),
                    284, 251, 12, new BigDecimal("24800.00"),
                    List.of("October", "November", "December"),
                    List.of(new BigDecimal("142300.00"), new BigDecimal("165850.00"), new BigDecimal("177600.00")),
                    List.of(new BigDecimal("52000.00"), new BigDecimal("58950.00"), new BigDecimal("65500.00"))),
            new BnmReport("Q3 2026 (Jul-Sep)",
                    new BigDecimal("438200.00"), new BigDecimal("161800.00"),
                    267, 236, 9, new BigDecimal("22150.00"),
                    List.of("July", "August", "September"),
                    List.of(new BigDecimal("132500.00"), new BigDecimal("148200.00"), new BigDecimal("157500.00")),
                    List.of(new BigDecimal("48000.00"), new BigDecimal("55200.00"), new BigDecimal("58600.00"))),
            new BnmReport("Full Year 2026",
                    new BigDecimal("1814600.00"), new BigDecimal("664300.00"),
                    284, 251, 31, new BigDecimal("24800.00"),
                    List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
                    List.of(new BigDecimal("118400.00"), new BigDecimal("121800.00"), new BigDecimal("130600.00"),
                            new BigDecimal("138200.00"), new BigDecimal("142500.00"), new BigDecimal("139900.00"),
                            new BigDecimal("132500.00"), new BigDecimal("148200.00"), new BigDecimal("157500.00"),
                            new BigDecimal("142300.00"), new BigDecimal("165850.00"), new BigDecimal("177600.00")),
                    List.of(new BigDecimal("42000.00"), new BigDecimal("45100.00"), new BigDecimal("48800.00"),
                            new BigDecimal("51200.00"), new BigDecimal("53400.00"), new BigDecimal("49700.00"),
                            new BigDecimal("48000.00"), new BigDecimal("55200.00"), new BigDecimal("58600.00"),
                            new BigDecimal("52000.00"), new BigDecimal("58950.00"), new BigDecimal("65500.00")))
    );

    public ReconciliationSummary getReconciliationSummary() {
        return reconciliationSummary;
    }

    public synchronized List<ReconciliationException> getReconciliationExceptions() {
        return List.copyOf(reconciliationExceptions);
    }

    public synchronized ReconciliationException resolveException(String id) {
        for (int i = 0; i < reconciliationExceptions.size(); i++) {
            ReconciliationException exception = reconciliationExceptions.get(i);
            if (exception.id().equals(id)) {
                ReconciliationException resolved = new ReconciliationException(
                        exception.id(), exception.referenceId(), exception.type(),
                        exception.expectedAmount(), exception.recordedAmount(),
                        exception.issue(), "Resolved");
                reconciliationExceptions.set(i, resolved);
                return resolved;
            }
        }
        throw new IllegalArgumentException("Reconciliation exception was not found.");
    }

    public List<AuditEntry> filterAuditEntries(String user, String action, String date) {
        return auditEntries.stream()
                .filter(entry -> user == null || user.isBlank()
                        || entry.userEmail().toLowerCase().contains(user.trim().toLowerCase()))
                .filter(entry -> action == null || action.isBlank()
                        || entry.action().equalsIgnoreCase(action.trim()))
                .filter(entry -> date == null || date.isBlank()
                        || entry.timestamp().toLocalDate().toString().equals(date.trim()))
                .toList();
    }

    public BnmReport getBnmReport(String period) {
        if (period != null && !period.isBlank()) {
            for (BnmReport report : bnmReports) {
                if (report.period().equalsIgnoreCase(period.trim())) {
                    return report;
                }
            }
        }
        return bnmReports.get(0);
    }

    public List<String> getBnmPeriods() {
        return bnmReports.stream().map(BnmReport::period).toList();
    }
}
