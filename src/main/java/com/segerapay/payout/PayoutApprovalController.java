package com.segerapay.payout;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/** Payout Approval and Disbursement Module (proposal 6.2.2) - MD Rashedur Rahman. */
@Controller
public class PayoutApprovalController {

    private final PayoutService payoutService;
    private final FraudRiskService fraudRiskService;

    public PayoutApprovalController(PayoutService payoutService, FraudRiskService fraudRiskService) {
        this.payoutService = payoutService;
        this.fraudRiskService = fraudRiskService;
    }

    @GetMapping("/payouts/approvals")
    public String queue(Model model) {
        model.addAttribute("queue", payoutService.approvalQueue());
        model.addAttribute("autoApproveLimit", fraudRiskService.getAutoApproveLimit());
        return "payout/approvals";
    }

    @PostMapping("/payouts/{id}/approve")
    public String approve(@PathVariable String id, @RequestParam(required = false) String remarks,
                          HttpSession session, RedirectAttributes flash) {
        SessionUser finance = CurrentUser.require(session, Role.FINANCE_OFFICER);
        return decide(id, flash, () -> payoutService.approve(find(id), finance.name(),
                        remarks == null || remarks.isBlank() ? "Approved" : remarks),
                "Payout " + id + " approved. The customer's eWallet has been credited.");
    }

    @PostMapping("/payouts/{id}/reject")
    public String reject(@PathVariable String id, @RequestParam(required = false) String remarks,
                         HttpSession session, RedirectAttributes flash) {
        SessionUser finance = CurrentUser.require(session, Role.FINANCE_OFFICER);
        return decide(id, flash, () -> payoutService.reject(find(id), finance.name(), remarks),
                "Payout " + id + " rejected.");
    }

    @GetMapping("/payouts/disbursements")
    public String disbursements(Model model) {
        List<Payout> all = payoutService.findAll();
        model.addAttribute("payouts", all.stream().filter(p -> p.getStatus() != PayoutStatus.CANCELLED
                && p.getStatus() != PayoutStatus.SUBMITTED).toList());
        model.addAttribute("creditedCount", payoutService.count(PayoutStatus.CREDITED));
        model.addAttribute("creditedTotal", payoutService.totalAmount(PayoutStatus.CREDITED));
        model.addAttribute("rejectedCount", payoutService.count(PayoutStatus.REJECTED));
        model.addAttribute("pendingCount", payoutService.count(PayoutStatus.PENDING_APPROVAL));
        model.addAttribute("pendingTotal", payoutService.totalAmount(PayoutStatus.PENDING_APPROVAL));
        return "payout/disbursements";
    }

    private Payout find(String id) {
        return payoutService.findById(id).orElseThrow(() -> new IllegalStateException("Payout not found"));
    }

    private String decide(String id, RedirectAttributes flash, Runnable action, String message) {
        try {
            action.run();
            flash.addFlashAttribute("success", message);
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/payouts/" + id;
    }
}
