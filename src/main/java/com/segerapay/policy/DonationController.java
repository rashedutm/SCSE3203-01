package com.segerapay.policy;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.SessionUser;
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
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DonationController {
    private final DonationService donationService;
    private final CharityService charityService;
    private final WalletService walletService;

    public DonationController(DonationService donationService, CharityService charityService, WalletService walletService) {
        this.donationService = donationService;
        this.charityService = charityService;
        this.walletService = walletService;
    }

    @ModelAttribute
    public void common(HttpSession session, Model model) {
        String email = CurrentUser.get(session).email();
        model.addAttribute("balance", walletService.getBalance(email));
        model.addAttribute("charities", charityService.findActive());
        model.addAttribute("donations", donationService.findByCustomer(email));
    }

    @GetMapping("/donate")
    public String form(Model model) {
        model.addAttribute("form", new DonationForm());
        return "policy/donate";
    }

    @PostMapping("/donate/confirm")
    public String confirm(@Valid @ModelAttribute("form") DonationForm form, BindingResult result,
                          HttpSession session, Model model) {
        Charity charity = validate(form, result, CurrentUser.get(session).email());
        if (result.hasErrors()) {
            return "policy/donate";
        }
        model.addAttribute("charity", charity);
        return "policy/donate-confirm";
    }

    @PostMapping("/donate/complete")
    public String complete(@Valid @ModelAttribute("form") DonationForm form, BindingResult result,
                           HttpSession session, Model model) {
        SessionUser user = CurrentUser.get(session);
        if (result.hasErrors()) {
            validate(form, result, user.email());
            return "policy/donate";
        }
        try {
            Donation donation = donationService.complete(form, user.email(), user.name());
            return "redirect:/donate/receipt/" + donation.receiptNumber();
        } catch (IllegalArgumentException | IllegalStateException e) {
            result.reject("donationFailed", e.getMessage());
            return "policy/donate";
        }
    }

    @GetMapping("/donate/receipt/{id}")
    public String receipt(@PathVariable String id, HttpSession session, Model model) {
        Donation donation = donationService.findByReceipt(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donation receipt not found"));
        if (!donation.donorEmail().equalsIgnoreCase(CurrentUser.get(session).email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This receipt belongs to another customer");
        }
        model.addAttribute("donation", donation);
        return "policy/donation-receipt";
    }

    private Charity validate(DonationForm form, BindingResult result, String email) {
        if (result.hasErrors()) {
            return null;
        }
        try {
            return donationService.validateAndGetCharity(form, email);
        } catch (IllegalArgumentException e) {
            result.reject("invalidDonation", e.getMessage());
            return null;
        }
    }
}
