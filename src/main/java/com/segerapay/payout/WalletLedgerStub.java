package com.segerapay.payout;

import com.segerapay.wallet.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * PHASE 1 adapter for the shared in-memory wallet ledger.
 * Phase 2: call wallet credit inside the same @Transactional method as approval,
 * so a payout can never be "paid" without the wallet being credited (proposal 6.2.2).
 */
@Component
public class WalletLedgerStub {

    private static final Logger log = LoggerFactory.getLogger(WalletLedgerStub.class);
    private final WalletService walletService;

    public WalletLedgerStub(WalletService walletService) {
        this.walletService = walletService;
    }

    public void credit(String customerEmail, BigDecimal amount, String reference) {
        walletService.credit(customerEmail, amount, reference, "Payout credited");
        log.info("[DEMO] Credited RM {} to wallet of {} (ref {})", amount, customerEmail, reference);
    }
}
