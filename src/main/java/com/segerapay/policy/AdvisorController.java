package com.segerapay.policy;

import com.segerapay.common.auth.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdvisorController {
    private final AdvisorService advisorService;

    public AdvisorController(AdvisorService advisorService) {
        this.advisorService = advisorService;
    }

    @GetMapping("/advisor")
    public String advisor(HttpSession session, Model model) {
        model.addAttribute("recommendation", advisorService.recommend(CurrentUser.get(session).email()));
        return "policy/advisor";
    }
}
