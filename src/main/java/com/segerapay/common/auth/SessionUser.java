package com.segerapay.common.auth;

import java.io.Serializable;

/**
 * The logged-in user, stored in the HttpSession under {@link #SESSION_KEY}.
 * Phase 2: built from the User entity after the password + OTP check (Yousra's module).
 */
public record SessionUser(String id, String name, String email, Role role) implements Serializable {
    public static final String SESSION_KEY = "currentUser";

    public String getInitials() {
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }
}
