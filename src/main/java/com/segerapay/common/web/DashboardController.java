package com.segerapay.common.web;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.payout.PayoutService;
import com.segerapay.payout.PayoutStatus;
import com.segerapay.payout.RiskLevel;
import com.segerapay.wallet.WalletService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * One dashboard per role. Numbers marked DEMO in the templates are dummy values
 * that each module owner will replace with real data in Phase 2.
 */
@Controller
public class DashboardController {

    private final PayoutService payoutService;
    private final WalletService walletService;

    public DashboardController(PayoutService payoutService, WalletService walletService) {
        this.payoutService = payoutService;
        this.walletService = walletService;
    }

    @GetMapping("/customer/dashboard")
    public String customer(HttpSession session, Model model) {
        String email = CurrentUser.get(session).email();
        model.addAttribute("myPayouts", payoutService.findByCustomer(email));
        model.addAttribute("walletBalance", walletService.getBalance(email));
        return "dashboard/customer";
    }

    @GetMapping("/claims/dashboard")
    public String claims(Model model) {
        model.addAttribute("submitted", payoutService.count(PayoutStatus.SUBMITTED));
        model.addAttribute("pending", payoutService.count(PayoutStatus.PENDING_APPROVAL));
        model.addAttribute("credited", payoutService.count(PayoutStatus.CREDITED));
        model.addAttribute("rejected", payoutService.count(PayoutStatus.REJECTED));
        model.addAttribute("recent", payoutService.findAll().stream().limit(6).toList());
        return "dashboard/claims";
    }

    @GetMapping("/finance/dashboard")
    public String finance(Model model) {
        model.addAttribute("pending", payoutService.count(PayoutStatus.PENDING_APPROVAL));
        model.addAttribute("pendingTotal", payoutService.totalAmount(PayoutStatus.PENDING_APPROVAL));
        model.addAttribute("highRisk", payoutService.approvalQueue().stream().filter(p -> p.getRiskLevel() == RiskLevel.HIGH).count());
        model.addAttribute("creditedTotal", payoutService.totalAmount(PayoutStatus.CREDITED));
        model.addAttribute("queue", payoutService.approvalQueue().stream().limit(5).toList());
        model.addAttribute("pendingWithdrawals", walletService.countPendingWithdrawals());
        return "dashboard/finance";
    }

    @GetMapping("/admin/dashboard")
    public String admin(Model model) {
        model.addAttribute("totalPayouts", payoutService.findAll().size());
        model.addAttribute("highRisk", payoutService.count(RiskLevel.HIGH));
        model.addAttribute("creditedTotal", payoutService.totalAmount(PayoutStatus.CREDITED));
        model.addAttribute("byStatus", payoutService.countsByStatus());
        return "dashboard/admin";
    }
}
