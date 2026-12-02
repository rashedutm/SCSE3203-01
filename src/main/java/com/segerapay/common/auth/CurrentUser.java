package com.segerapay.common.auth;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

/** Small helper for controllers: get the logged-in user and check roles for actions (e.g. approve). */
public final class CurrentUser {

    private CurrentUser() {}

    public static SessionUser get(HttpSession session) {
        return (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
    }

    public static SessionUser require(HttpSession session, Role... allowed) {
        SessionUser user = get(session);
        if (user == null || !Arrays.asList(allowed).contains(user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your role cannot do this action");
        }
        return user;
    }
}
