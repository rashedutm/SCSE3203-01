package com.segerapay.user;

import com.segerapay.common.auth.CurrentUser;
import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class SecurityKycController {

    private static final String PENDING_USER_KEY = "pendingUser";
    private static final String NOT_SUBMITTED = "Not submitted";

    private final EkycService ekycService;

    public SecurityKycController(EkycService ekycService) {
        this.ekycService = ekycService;
    }

    @GetMapping("/otp")
    public String otpPage(HttpSession session, Model model) {
        SessionUser pendingUser = pendingUser(session);
        if (pendingUser == null) {
            return "redirect:/login";
        }
        model.addAttribute("pendingUser", pendingUser);
        return "user/otp";
    }

    @PostMapping("/otp")
    public String verifyOtp(@RequestParam(defaultValue = "") String code,
                            HttpSession session, Model model) {
        SessionUser pendingUser = pendingUser(session);
        if (pendingUser == null) {
            return "redirect:/login";
        }
        if (!code.matches("\\d{6}")) {
            model.addAttribute("pendingUser", pendingUser);
            model.addAttribute("error", "Enter a 6-digit verification code.");
            return "user/otp";
        }

        session.setAttribute(SessionUser.SESSION_KEY, pendingUser);
        session.removeAttribute(PENDING_USER_KEY);
        return "redirect:" + pendingUser.role().getHomeUrl();
    }

    @GetMapping("/otp/resend")
    public String resendOtpGet(RedirectAttributes flash) {
        return resendOtp(flash);
    }

    @PostMapping("/otp/resend")
    public String resendOtpPost(RedirectAttributes flash) {
        return resendOtp(flash);
    }

    @GetMapping("/ekyc")
    public String ekycPage(HttpSession session, Model model) {
        SessionUser customer = CurrentUser.require(session, Role.CUSTOMER);
        addEkycModel(model, submissionFor(customer));
        return "user/ekyc";
    }

    @PostMapping("/ekyc")
    public String submitEkyc(@RequestParam String icNumber,
                             @RequestParam String fullName,
                             @RequestParam String address,
                             @RequestParam(required = false) MultipartFile document,
                             HttpSession session, Model model,
                             RedirectAttributes flash) {
        SessionUser customer = CurrentUser.require(session, Role.CUSTOMER);
        String documentName = document == null || document.isEmpty()
                ? ""
                : document.getOriginalFilename();
        try {
            ekycService.submitEkyc(customer.email(), fullName, icNumber, address, documentName);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            addEkycModel(model, submissionFor(customer));
            return "user/ekyc";
        }

        flash.addFlashAttribute("success", "Your eKYC information has been submitted for review.");
        return "redirect:/ekyc";
    }

    @GetMapping("/ekyc/reviews")
    public String ekycReviews(HttpSession session, Model model) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        List<EkycSubmission> submissions = ekycService.getAllSubmissions().stream()
                .filter(submission -> !NOT_SUBMITTED.equals(submission.status()))
                .toList();
        model.addAttribute("submissions", submissions);
        return "user/ekyc-reviews";
    }

    @GetMapping("/ekyc/reviews/{id}")
    public String ekycReviewDetail(@PathVariable String id, HttpSession session, Model model) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        EkycSubmission submission = findSubmission(id);
        if (NOT_SUBMITTED.equals(submission.status())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "eKYC submission was not submitted");
        }
        model.addAttribute("submission", submission);
        return "user/ekyc-review-detail";
    }

    @PostMapping("/ekyc/reviews/{id}")
    public String reviewEkyc(@PathVariable String id,
                             @RequestParam String decision,
                             @RequestParam(required = false, defaultValue = "") String remarks,
                             HttpSession session, RedirectAttributes flash) {
        CurrentUser.require(session, Role.CLAIMS_OFFICER);
        try {
            ekycService.reviewSubmission(id, decision, remarks);
            flash.addFlashAttribute("success", "eKYC submission reviewed.");
            return "redirect:/ekyc/reviews";
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
            return "redirect:/ekyc/reviews/" + id;
        }
    }

    private String resendOtp(RedirectAttributes flash) {
        flash.addFlashAttribute("success", "A new 6-digit verification code has been sent to your email.");
        return "redirect:/otp";
    }

    private SessionUser pendingUser(HttpSession session) {
        Object pendingUser = session.getAttribute(PENDING_USER_KEY);
        return pendingUser instanceof SessionUser user ? user : null;
    }

    private EkycSubmission submissionFor(SessionUser customer) {
        return ekycService.getByCustomerEmail(customer.email())
                .orElse(new EkycSubmission("", customer.email(), customer.name(),
                        "", "", "", NOT_SUBMITTED, null, ""));
    }

    private void addEkycModel(Model model, EkycSubmission submission) {
        model.addAttribute("submission", submission);
    }

    private EkycSubmission findSubmission(String id) {
        return ekycService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "eKYC submission was not found"));
    }
}
