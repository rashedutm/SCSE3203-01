package com.segerapay.common.web;

import com.segerapay.common.layout.MenuSection;
import com.segerapay.common.layout.NavigationMenu;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Shows a "coming soon" page for sidebar links that nobody has built yet,
 * so the demo never hits a 404.
 *
 * TEAM: when you build a real page, DELETE its URL from this list first,
 * otherwise Spring fails to start with "Ambiguous mapping".
 */
@Controller
public class PlaceholderController {

    @GetMapping({
            // Yousra - User, Security & Compliance
            "/profile", "/ekyc", "/ekyc/reviews", "/reconciliation",
            "/admin/users", "/admin/audit-log", "/admin/bnm-report",
            // Tanzid - eWallet
            "/wallet", "/wallet/withdraw", "/wallet/bank-accounts", "/notifications", "/withdrawals",
            // Arnob - Policy & Reinvestment
            "/policies", "/reinvest", "/donate", "/advisor", "/admin/products", "/admin/charities"
    })
    public String comingSoon(HttpServletRequest request, Model model) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        MenuSection section = NavigationMenu.sectionOf(path).orElse(null);
        model.addAttribute("section", section);
        model.addAttribute("pageTitle", section == null ? "Coming soon" : section.items().get(0).label());
        return "placeholder";
    }
}
