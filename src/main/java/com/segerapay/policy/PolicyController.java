package com.segerapay.policy;

import com.segerapay.common.auth.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping("/policies")
    public String myPolicies(HttpSession session, Model model) {
        String email = CurrentUser.get(session).email();
        model.addAttribute("policies", policyService.findByCustomer(email));
        model.addAttribute("activeCount", policyService.countActiveByCustomer(email));
        model.addAttribute("activeCoverage", policyService.totalActiveCoverageByCustomer(email));
        return "policy/my-policies";
    }

    @GetMapping("/policies/{id}")
    public String detail(@PathVariable String id, HttpSession session, Model model) {
        InsurancePolicy policy = policyService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Policy " + id + " not found"));
        if (!policy.customerEmail().equalsIgnoreCase(CurrentUser.get(session).email())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This policy belongs to another customer");
        }
        model.addAttribute("policy", policy);
        return "policy/detail";
    }
}
