package com.segerapay.common.auth;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final DemoUsers demoUsers;

    public AuthController(DemoUsers demoUsers) {
        this.demoUsers = demoUsers;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (session.getAttribute(SessionUser.SESSION_KEY) != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("demoUsers", demoUsers.all());
        model.addAttribute("demoPassword", DemoUsers.DEMO_PASSWORD);
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        return demoUsers.authenticate(email, password)
                .map(user -> {
                    session.removeAttribute(SessionUser.SESSION_KEY);
                    session.setAttribute("pendingUser", user);
                    // Phase 2: go to the OTP page first (Security & eKYC module).
                    return "redirect:/otp";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Wrong email or password.");
                    model.addAttribute("email", email);
                    model.addAttribute("demoUsers", demoUsers.all());
                    model.addAttribute("demoPassword", DemoUsers.DEMO_PASSWORD);
                    return "auth/login";
                });
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}
