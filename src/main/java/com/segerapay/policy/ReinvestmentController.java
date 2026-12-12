package com.segerapay.policy;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.wallet.WalletService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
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

import java.math.BigDecimal;

@Controller
public class ReinvestmentController {
    private final ReinvestmentService reinvestmentService;
    private final PolicyService policyService;
    private final ProductService productService;
    private final WalletService walletService;

    public ReinvestmentController(ReinvestmentService reinvestmentService, PolicyService policyService,
                                  ProductService productService, WalletService walletService) {
        this.reinvestmentService = reinvestmentService;
        this.policyService = policyService;
        this.productService = productService;
        this.walletService = walletService;
    }

    @ModelAttribute
    public void common(HttpSession session, Model model) {
        String email = CurrentUser.get(session).email();
        model.addAttribute("balance", walletService.getBalance(email));
        model.addAttribute("products", productService.findActive());
        model.addAttribute("premiumPolicies", policyService.findPremiumEligibleByCustomer(email));
        model.addAttribute("reinvestmentTypes", ReinvestmentType.values());
    }

    @GetMapping("/reinvest")
    public String form(@RequestParam(required = false) String productId,
                       @RequestParam(required = false) BigDecimal amount, Model model) {
        ReinvestmentForm form = new ReinvestmentForm();
        if (productId != null && productService.findById(productId).filter(ReinvestmentProduct::isActive).isPresent()) {
            form.setProductId(productId);
        }
        form.setAmount(amount);
        model.addAttribute("form", form);
        return "policy/reinvest";
    }

    @PostMapping("/reinvest/confirm")
    public String confirm(@Valid @ModelAttribute("form") ReinvestmentForm form, BindingResult result,
                          HttpSession session, Model model) {
        String email = CurrentUser.get(session).email();
        ReinvestmentSelection selection = validate(form, result, email);
        if (result.hasErrors()) {
            return "policy/reinvest";
        }
        model.addAttribute("selection", selection);
        return "policy/reinvest-confirm";
    }

    @PostMapping("/reinvest/complete")
    public String complete(@Valid @ModelAttribute("form") ReinvestmentForm form, BindingResult result,
                           HttpSession session, Model model) {
        String email = CurrentUser.get(session).email();
        if (result.hasErrors()) {
            validate(form, result, email);
            return "policy/reinvest";
        }
        try {
            Reinvestment reinvestment = reinvestmentService.complete(form, email);
            return "redirect:/reinvest/success/" + reinvestment.id();
        } catch (IllegalArgumentException | IllegalStateException e) {
            result.reject("reinvestmentFailed", e.getMessage());
            return "policy/reinvest";
        }
    }

    @GetMapping("/reinvest/success/{id}")
    public String success(@PathVariable String id, HttpSession session, Model model) {
        Reinvestment reinvestment = reinvestmentService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reinvestment not found"));
        if (!reinvestment.customerEmail().equalsIgnoreCase(CurrentUser.get(session).email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This reinvestment belongs to another customer");
        }
        model.addAttribute("reinvestment", reinvestment);
        return "policy/reinvest-success";
    }

    private ReinvestmentSelection validate(ReinvestmentForm form, BindingResult result, String email) {
        if (result.hasErrors()) {
            return null;
        }
        try {
            return reinvestmentService.validateAndGetSelection(form, email);
        } catch (IllegalArgumentException e) {
            result.reject("invalidReinvestment", e.getMessage());
            return null;
        }
    }
}
