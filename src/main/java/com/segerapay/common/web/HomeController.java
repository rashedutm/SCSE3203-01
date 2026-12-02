package com.segerapay.common.web;

import com.segerapay.common.auth.CurrentUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    /** "/" and "/dashboard" send each role to its own dashboard. */
    @GetMapping({"/", "/dashboard"})
    public String home(HttpSession session) {
        return "redirect:" + CurrentUser.get(session).role().getHomeUrl();
    }
}
