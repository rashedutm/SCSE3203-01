package com.segerapay.common.web;

import com.segerapay.common.layout.MenuSection;
import com.segerapay.common.layout.NavigationMenu;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

/**
 * Shows a "coming soon" page for sidebar links that nobody has built yet,
 * so the demo never hits a 404.
 *
 * TEAM: when you build a real page, DELETE its URL from this list first,
 * otherwise Spring fails to start with "Ambiguous mapping".
 */
@Controller
public class PlaceholderController {

    // Phase 1: every sidebar page is now built, so no URL is mapped here.
    // To use it again for a new unbuilt page, add:  @GetMapping({"/your/url"})
    public String comingSoon(HttpServletRequest request, Model model) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        MenuSection section = NavigationMenu.sectionOf(path).orElse(null);
        model.addAttribute("section", section);
        model.addAttribute("pageTitle", section == null ? "Coming soon" : section.items().get(0).label());
        return "placeholder";
    }
}
