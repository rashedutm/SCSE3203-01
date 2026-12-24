package com.segerapay;

import com.segerapay.policy.AdvisorRecommendation;
import com.segerapay.policy.AdvisorService;
import com.segerapay.policy.ProductService;
import com.segerapay.wallet.NotificationService;
import com.segerapay.wallet.WalletService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletAndAdvisorServiceTests {
    @Test
    void walletCreditsDebitsAndRejectsOverdrafts() {
        WalletService wallet = new WalletService(new NotificationService());
        int historyBefore = wallet.getHistory("customer@segerapay.test", null).size();
        wallet.credit("Customer@SegeraPay.test", new BigDecimal("30.00"), "PO-1", "Payout");
        assertEquals(new BigDecimal("5000.00"), wallet.getBalance("customer@segerapay.test"));
        wallet.debit("customer@segerapay.test", new BigDecimal("100.00"), "DN-1", "Donation");
        assertEquals(new BigDecimal("4900.00"), wallet.getBalance("customer@segerapay.test"));
        assertEquals(historyBefore + 2, wallet.getHistory("customer@segerapay.test", null).size());
        assertThrows(IllegalStateException.class, () -> wallet.debit("customer@segerapay.test",
                new BigDecimal("5000.00"), "RV-1", "Reinvestment"));
        assertEquals(new BigDecimal("4900.00"), wallet.getBalance("customer@segerapay.test"));
    }

    @Test
    void advisorUsesReserveRiskAndProductMinimumRules() {
        WalletService wallet = new WalletService(new NotificationService());
        AdvisorService advisor = new AdvisorService(wallet, new ProductService());
        AdvisorRecommendation initial = advisor.recommend("customer@segerapay.test");
        assertTrue(initial.available());
        assertEquals(new BigDecimal("3000.00"), initial.recommendedAmount());
        assertEquals("PRD-001", initial.product().getId());
        assertEquals(6, initial.investmentProjection().size());
        assertTrue(initial.projectedFiveYearGain().compareTo(BigDecimal.ZERO) > 0);

        wallet.debit("customer@segerapay.test", new BigDecimal("3170.00"), "RV-2", "Reinvestment");
        AdvisorRecommendation lowerBalance = advisor.recommend("customer@segerapay.test");
        assertEquals(new BigDecimal("1800.00"), lowerBalance.balance());
        assertEquals(new BigDecimal("800.00"), lowerBalance.recommendedAmount());
        assertEquals("PRD-003", lowerBalance.product().getId());

        wallet.debit("customer@segerapay.test", new BigDecimal("1000.00"), "DN-2", "Donation");
        AdvisorRecommendation unavailable = advisor.recommend("customer@segerapay.test");
        assertFalse(unavailable.available());
    }
}
