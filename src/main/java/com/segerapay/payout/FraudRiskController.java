package com.segerapay.payout;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/** Fraud and Risk Detection Module (proposal 6.2.3) - MD Rashedur Rahman. */
@Controller
public class FraudRiskController {

    private final PayoutService payoutService;
    private final FraudRiskService fraudRiskService;

    public FraudRiskController(PayoutService payoutService, FraudRiskService fraudRiskService) {
        this.payoutService = payoutService;
        this.fraudRiskService = fraudRiskService;
    }

    @GetMapping("/payouts/fraud")
    public String alerts(Model model) {
        model.addAttribute("flagged", payoutService.flagged());
        model.addAttribute("high", payoutService.count(RiskLevel.HIGH));
        model.addAttribute("medium", payoutService.count(RiskLevel.MEDIUM));
        model.addAttribute("low", payoutService.count(RiskLevel.LOW));
        model.addAttribute("byRule", payoutService.countsByRule());
        return "payout/fraud-alerts";
    }

    @GetMapping("/payouts/fraud/rules")
    public String rules(Model model) {
        model.addAttribute("rules", fraudRiskService.getRules());
        model.addAttribute("risk", fraudRiskService);
        return "payout/risk-rules";
    }

    /** Saves rule thresholds. Field names are like R1_threshold, R1_points, R1_enabled. */
    @PostMapping("/payouts/fraud/rules")
    public String saveRules(HttpServletRequest request, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.ADMIN);
        try {
            for (RiskRule rule : fraudRiskService.getRules()) {
                String t = request.getParameter(rule.getCode() + "_threshold");
                if (t != null && !t.isBlank()) rule.setThreshold(Double.parseDouble(t));
                rule.setPoints(Integer.parseInt(request.getParameter(rule.getCode() + "_points")));
                rule.setEnabled(request.getParameter(rule.getCode() + "_enabled") != null);
            }
            fraudRiskService.setMediumFrom(Integer.parseInt(request.getParameter("mediumFrom")));
            fraudRiskService.setHighFrom(Integer.parseInt(request.getParameter("highFrom")));
            fraudRiskService.setAutoApproveLimit(new BigDecimal(request.getParameter("autoApproveLimit")));
            flash.addFlashAttribute("success", "Risk rules saved. New payouts will be scored with these settings.");
        } catch (NumberFormatException | NullPointerException e) {
            flash.addFlashAttribute("error", "Please enter valid numbers in every field.");
        }
        return "redirect:/payouts/fraud/rules";
    }
}
