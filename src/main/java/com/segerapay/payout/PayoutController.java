package com.segerapay.payout;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/**
 * Payout Management Module (proposal 6.2.1) - MD Rashedur Rahman.
 * Staff pages live under /payouts, customer pages under /my-payouts.
 */
@Controller
public class PayoutController {

    private final PayoutService payoutService;

    public PayoutController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @ModelAttribute
    public void common(Model model) {
        model.addAttribute("types", PayoutType.values());
        model.addAttribute("statuses", PayoutStatus.values());
    }

    // ================================================================ staff

    @GetMapping("/payouts")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) PayoutType type,
                       @RequestParam(required = false) PayoutStatus status,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        model.addAttribute("payouts", payoutService.search(q, type, status, from, to));
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "payout/list";
    }

    @GetMapping("/payouts/new")
    public String createForm(Model model) {
        model.addAttribute("form", new PayoutForm());
        model.addAttribute("customers", payoutService.getCustomers());
        model.addAttribute("editId", null);
        return "payout/form";
    }

    @PostMapping("/payouts/new")
    public String create(@Valid @ModelAttribute("form") PayoutForm form, BindingResult result,
                         HttpSession session, Model model, RedirectAttributes flash) {
        SessionUser officer = CurrentUser.require(session, Role.CLAIMS_OFFICER);
        if (result.hasErrors()) {
            model.addAttribute("customers", payoutService.getCustomers());
            model.addAttribute("editId", null);
            return "payout/form";
        }
        Payout p = payoutService.createByOfficer(form, officer.name());
        flash.addFlashAttribute("success", p.getStatus() == PayoutStatus.CREDITED
                ? "Payout " + p.getId() + " was low risk and auto-approved. The wallet has been credited."
                : "Payout " + p.getId() + " created and sent to the approval queue (risk: " + p.getRiskLevel().getLabel() + ").");
        return "redirect:/payouts/" + p.getId();
    }

    @GetMapping("/payouts/{id}")
    public String detail(@PathVariable String id, Model model) {
        model.addAttribute("payout", find(id));
        return "payout/detail";
    }

    @GetMapping("/payouts/{id}/edit")
    public String editForm(@PathVariable String id, HttpSession session, Model model) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        Payout p = find(id);
        PayoutForm form = new PayoutForm();
        form.setCustomerEmail(p.getCustomer().email());
        form.setType(p.getType());
        form.setAmount(p.getAmount());
        form.setRemarks(p.getRemarks());
        model.addAttribute("form", form);
        model.addAttribute("customers", payoutService.getCustomers());
        model.addAttribute("editId", id);
        return "payout/form";
    }

    @PostMapping("/payouts/{id}/edit")
    public String edit(@PathVariable String id, @Valid @ModelAttribute("form") PayoutForm form, BindingResult result,
                       HttpSession session, Model model, RedirectAttributes flash) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        if (result.hasErrors()) {
            model.addAttribute("customers", payoutService.getCustomers());
            model.addAttribute("editId", id);
            return "payout/form";
        }
        return act(id, flash, p -> payoutService.update(p, form), "Payout updated and risk re-checked.");
    }

    @PostMapping("/payouts/{id}/forward")
    public String forward(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        return act(id, flash, payoutService::forwardForApproval, "Claim verified and sent to the finance approval queue.");
    }

    @PostMapping("/payouts/{id}/cancel")
    public String cancel(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        return act(id, flash, payoutService::cancel, "Payout cancelled.");
    }

    @GetMapping("/payouts/report")
    public String report(Model model) {
        model.addAttribute("byType", payoutService.totalsByType());
        model.addAttribute("byStatus", payoutService.countsByStatus());
        model.addAttribute("payouts", payoutService.findAll());
        return "payout/report";
    }

    // ================================================================ customer

    @GetMapping("/my-payouts")
    public String myPayouts(HttpSession session, Model model) {
        model.addAttribute("payouts", payoutService.findByCustomer(CurrentUser.get(session).email()));
        return "payout/my-payouts";
    }

    @GetMapping("/my-payouts/new")
    public String claimForm(HttpSession session, Model model) {
        PayoutForm form = new PayoutForm();
        form.setType(PayoutType.CLAIM);
        model.addAttribute("form", form);
        model.addAttribute("policy", payoutService.findCustomer(CurrentUser.get(session).email()).orElse(null));
        return "payout/claim-form";
    }

    @PostMapping("/my-payouts/new")
    public String submitClaim(@Valid @ModelAttribute("form") PayoutForm form, BindingResult result,
                              HttpSession session, Model model, RedirectAttributes flash) {
        SessionUser customer = CurrentUser.require(session, Role.CUSTOMER);
        form.setCustomerEmail(customer.email());     // a customer can only claim for themselves
        if (result.hasErrors() && !(result.getErrorCount() == 1 && result.hasFieldErrors("customerEmail"))) {
            model.addAttribute("policy", payoutService.findCustomer(customer.email()).orElse(null));
            return "payout/claim-form";
        }
        Payout p = payoutService.submitByCustomer(form, customer.name());
        flash.addFlashAttribute("success", "Claim " + p.getId() + " submitted. You can follow its progress here.");
        return "redirect:/my-payouts/" + p.getId();
    }

    @GetMapping("/my-payouts/{id}")
    public String myPayoutDetail(@PathVariable String id, HttpSession session, Model model) {
        Payout p = find(id);
        if (!p.getCustomer().email().equalsIgnoreCase(CurrentUser.get(session).email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This payout belongs to another customer");
        }
        model.addAttribute("payout", p);
        return "payout/my-payout-detail";
    }

    // ================================================================ helpers

    private Payout find(String id) {
        return payoutService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payout " + id + " not found"));
    }

    private String act(String id, RedirectAttributes flash, java.util.function.Consumer<Payout> action, String message) {
        try {
            action.accept(find(id));
            flash.addFlashAttribute("success", message);
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/payouts/" + id;
    }
}
