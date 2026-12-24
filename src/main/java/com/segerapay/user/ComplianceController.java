package com.segerapay.user;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ComplianceController {

    private final ComplianceService complianceService;

    public ComplianceController(ComplianceService complianceService) {
        this.complianceService = complianceService;
    }

    @GetMapping("/reconciliation")
    public String reconciliation(HttpSession session, Model model) {
        CurrentUser.require(session, Role.FINANCE_OFFICER, Role.ADMIN);
        model.addAttribute("summary", complianceService.getReconciliationSummary());
        model.addAttribute("exceptions", complianceService.getReconciliationExceptions());
        return "user/reconciliation";
    }

    @PostMapping("/reconciliation/{id}/resolve")
    public String resolveException(@PathVariable String id, HttpSession session,
                                   RedirectAttributes flash) {
        CurrentUser.require(session, Role.FINANCE_OFFICER, Role.ADMIN);
        try {
            ComplianceService.ReconciliationException resolved = complianceService.resolveException(id);
            flash.addFlashAttribute("success",
                    "Reconciliation exception " + resolved.referenceId() + " marked as resolved.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/reconciliation";
    }

    @GetMapping("/admin/audit-log")
    public String auditLog(@RequestParam(required = false) String user,
                           @RequestParam(required = false) String action,
                           @RequestParam(required = false) String date,
                           HttpSession session, Model model) {
        CurrentUser.require(session, Role.ADMIN);
        model.addAttribute("entries", complianceService.filterAuditEntries(user, action, date));
        model.addAttribute("user", user);
        model.addAttribute("action", action);
        model.addAttribute("date", date);
        return "user/audit-log";
    }

    @GetMapping("/admin/bnm-report")
    public String bnmReport(@RequestParam(required = false, defaultValue = "Q4 2026 (Oct–Dec)") String period,
                            HttpSession session, Model model) {
        CurrentUser.require(session, Role.ADMIN);
        model.addAttribute("report", complianceService.getBnmReport(period));
        model.addAttribute("period", period);
        model.addAttribute("periods", complianceService.getBnmPeriods());
        return "user/bnm-report";
    }
}
