package com.segerapay.wallet;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WalletServiceTest {
    private static final String CUSTOMER = "customer@segerapay.test";

    @Test
    void payoutCreditUpdatesBalanceAndHistory() {
        WalletService service = new WalletService(new NotificationService());

        service.credit(CUSTOMER, new BigDecimal("25.50"), "PO-2026-2001");

        assertEquals(new BigDecimal("4995.50"), service.getBalance(CUSTOMER));
        assertEquals("PO-2026-2001", service.getHistory(CUSTOMER, TransactionType.CREDIT)
                .get(0).reference());
    }

    @Test
    void totalWalletCreditsSumsCreditsAcrossWalletTransactions() {
        WalletService service = new WalletService(new NotificationService());

        assertEquals(new BigDecimal("25645.00"), service.getTotalWalletCredits());

        service.createWithdrawal(CUSTOMER, "Nur Aisyah Ahmad", "BA-1", new BigDecimal("25.00"));
        assertEquals(new BigDecimal("25645.00"), service.getTotalWalletCredits());

        service.credit("weijie.lim@example.test", new BigDecimal("10.50"), "PO-2026-2002");
        assertEquals(new BigDecimal("25655.50"), service.getTotalWalletCredits());
    }

    @Test
    void withdrawalCannotExceedBalanceAndRejectedRequestReturnsReservedFunds() {
        WalletService service = new WalletService(new NotificationService());

        assertThrows(IllegalArgumentException.class, () -> service.createWithdrawal(
                CUSTOMER, "Nur Aisyah Ahmad", "BA-1", new BigDecimal("5000.00")));
        assertEquals(new BigDecimal("4970.00"), service.getBalance(CUSTOMER));

        WithdrawalRequest request = service.createWithdrawal(
                CUSTOMER, "Nur Aisyah Ahmad", "BA-1", new BigDecimal("1000.00"));
        assertEquals(new BigDecimal("3970.00"), service.getBalance(CUSTOMER));

        service.rejectWithdrawal(request.id(), "Account details need verification");

        assertEquals(new BigDecimal("4970.00"), service.getBalance(CUSTOMER));
        assertEquals(WithdrawalStatus.REJECTED, service.findWithdrawal(request.id()).orElseThrow().status());
        assertThrows(IllegalArgumentException.class,
                () -> service.rejectWithdrawal(request.id(), "Duplicate decision"));
    }
}
