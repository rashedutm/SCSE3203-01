package com.segerapay.wallet;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class WalletController {
    private static final List<String> BANKS = List.of(
            "Maybank", "CIMB Bank", "Public Bank", "RHB Bank", "Hong Leong Bank", "AmBank"
    );

    private final WalletService walletService;
    private final NotificationService notificationService;

    public WalletController(WalletService walletService, NotificationService notificationService) {
        this.walletService = walletService;
        this.notificationService = notificationService;
    }

    @GetMapping("/wallet")
    public String wallet(@RequestParam(required = false) TransactionType type,
                         HttpSession session, Model model) {
        String email = CurrentUser.require(session, Role.CUSTOMER).email();
        model.addAttribute("balance", walletService.getBalance(email));
        model.addAttribute("transactions", walletService.getHistory(email, type));
        model.addAttribute("selectedType", type);
        model.addAttribute("transactionTypes", TransactionType.values());
        return "wallet/my-wallet";
    }

    @GetMapping("/wallet/bank-accounts")
    public String bankAccounts(HttpSession session, Model model) {
        String email = CurrentUser.require(session, Role.CUSTOMER).email();
        model.addAttribute("accounts", walletService.getBankAccounts(email));
        model.addAttribute("form", new BankAccountForm());
        model.addAttribute("banks", BANKS);
        return "wallet/bank-accounts";
    }

    @PostMapping("/wallet/bank-accounts")
    public String addBankAccount(@Valid @ModelAttribute("form") BankAccountForm form,
                                 BindingResult result, HttpSession session, Model model,
                                 RedirectAttributes flash) {
        SessionUser customer = CurrentUser.require(session, Role.CUSTOMER);
        if (result.hasErrors()) {
            model.addAttribute("accounts", walletService.getBankAccounts(customer.email()));
            model.addAttribute("banks", BANKS);
            return "wallet/bank-accounts";
        }
        try {
            walletService.addBankAccount(customer.email(), form);
            flash.addFlashAttribute("success", "Bank account linked.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/wallet/bank-accounts";
    }

    @PostMapping("/wallet/bank-accounts/{id}/remove")
    public String removeBankAccount(@PathVariable String id, HttpSession session, RedirectAttributes flash) {
        String email = CurrentUser.require(session, Role.CUSTOMER).email();
        if (walletService.removeBankAccount(email, id)) {
            flash.addFlashAttribute("success", "Bank account removed.");
        } else {
            flash.addFlashAttribute("error", "That linked bank account was not found.");
        }
        return "redirect:/wallet/bank-accounts";
    }

    @GetMapping("/wallet/withdraw")
    public String withdraw(HttpSession session, Model model) {
        String email = CurrentUser.require(session, Role.CUSTOMER).email();
        model.addAttribute("balance", walletService.getBalance(email));
        model.addAttribute("accounts", walletService.getBankAccounts(email));
        model.addAttribute("form", new WithdrawalForm());
        return "wallet/withdraw";
    }

    @PostMapping("/wallet/withdraw/confirm")
    public String confirmWithdrawal(@Valid @ModelAttribute("form") WithdrawalForm form,
                                    BindingResult result, HttpSession session, Model model) {
        String email = CurrentUser.require(session, Role.CUSTOMER).email();
        BankAccount account = walletService.findBankAccount(email, form.getAccountId()).orElse(null);
        if (account == null) {
            result.rejectValue("accountId", "invalid", "Choose one of your linked bank accounts.");
        }
        if (form.getAmount() != null && form.getAmount().compareTo(walletService.getBalance(email)) > 0) {
            result.rejectValue("amount", "insufficient", "The amount cannot be more than your wallet balance.");
        }
        if (result.hasErrors()) {
            model.addAttribute("balance", walletService.getBalance(email));
            model.addAttribute("accounts", walletService.getBankAccounts(email));
            return "wallet/withdraw";
        }
        model.addAttribute("account", account);
        model.addAttribute("amount", form.getAmount());
        return "wallet/withdraw-confirm";
    }

    @PostMapping("/wallet/withdraw/submit")
    public String submitWithdrawal(@RequestParam String accountId, @RequestParam java.math.BigDecimal amount,
                                   HttpSession session, RedirectAttributes flash) {
        SessionUser customer = CurrentUser.require(session, Role.CUSTOMER);
        try {
            WithdrawalRequest request = walletService.createWithdrawal(
                    customer.email(), customer.name(), accountId, amount);
            flash.addFlashAttribute("success", "Withdrawal request submitted. Your wallet balance has been reserved.");
            return "redirect:/wallet/withdraw/success/" + request.id();
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/wallet/withdraw";
        }
    }

    @GetMapping("/wallet/withdraw/success/{id}")
    public String withdrawalSuccess(@PathVariable String id, HttpSession session, Model model) {
        SessionUser customer = CurrentUser.require(session, Role.CUSTOMER);
        WithdrawalRequest request = walletService.findWithdrawal(id)
                .filter(item -> item.customerEmail().equalsIgnoreCase(customer.email()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Withdrawal request not found."));
        model.addAttribute("request", request);
        return "wallet/withdraw-success";
    }

    @GetMapping("/withdrawals")
    public String withdrawalRequests(HttpSession session, Model model) {
        CurrentUser.require(session, Role.FINANCE_OFFICER);
        model.addAttribute("requests", walletService.getWithdrawalRequests());
        return "wallet/withdrawal-requests";
    }

    @PostMapping("/withdrawals/{id}/process")
    public String processWithdrawal(@PathVariable String id, @RequestParam(required = false) String remarks,
                                    HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.FINANCE_OFFICER);
        try {
            walletService.processWithdrawal(id, remarks);
            flash.addFlashAttribute("success", "Withdrawal " + id + " marked as processed.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/withdrawals";
    }

    @PostMapping("/withdrawals/{id}/reject")
    public String rejectWithdrawal(@PathVariable String id, @RequestParam(required = false) String remarks,
                                   HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.FINANCE_OFFICER);
        try {
            walletService.rejectWithdrawal(id, remarks);
            flash.addFlashAttribute("success", "Withdrawal " + id + " rejected and funds returned to the wallet.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/withdrawals";
    }

    @GetMapping("/notifications")
    public String notifications(HttpSession session, Model model) {
        SessionUser user = CurrentUser.get(session);
        model.addAttribute("notifications", notificationService.findByEmail(user.email()));
        model.addAttribute("unreadCount", notificationService.unreadCount(user.email()));
        return "wallet/notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markNotificationRead(@PathVariable String id, HttpSession session,
                                       RedirectAttributes flash) {
        String email = CurrentUser.get(session).email();
        if (!notificationService.markRead(email, id)) {
            flash.addFlashAttribute("error", "That notification was not found.");
        }
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllNotificationsRead(HttpSession session, RedirectAttributes flash) {
        notificationService.markAllRead(CurrentUser.get(session).email());
        flash.addFlashAttribute("success", "All notifications marked as read.");
        return "redirect:/notifications";
    }
}
