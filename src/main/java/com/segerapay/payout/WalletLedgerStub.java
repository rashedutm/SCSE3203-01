package com.segerapay.payout;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.segerapay.wallet.WalletService;

import java.math.BigDecimal;

/**
 * PHASE 1 STUB for the shared wallet ledger (owned by Tanzid, eWallet module).
 * Phase 2: replace with Tanzid's WalletService.credit(...) and call it inside the
 * same @Transactional method as the approval, so a payout can never be "paid"
 * without the wallet being credited (proposal 6.2.2).
 */
@Component
public class WalletLedgerStub {

    private static final Logger log = LoggerFactory.getLogger(WalletLedgerStub.class);

    private final WalletService walletService;

    public WalletLedgerStub(WalletService walletService) {
        this.walletService = walletService;
    }

    public void credit(String customerEmail, BigDecimal amount, String reference) {
        walletService.credit(customerEmail, amount, reference);
        log.info("[DEMO] Credited RM {} to wallet of {} (ref {})", amount, customerEmail, reference);
    }
}
