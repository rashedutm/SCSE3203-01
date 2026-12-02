package com.segerapay.common.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Runs before every page (proposal 6.1.2): no session -> go to login;
 * wrong role for the URL -> 403 page. This stops a customer opening an officer
 * page by typing its URL.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!AccessRules.isAllowed(path, user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your role cannot open this page");
        }
        return true;
    }
}
