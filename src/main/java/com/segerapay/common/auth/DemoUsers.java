package com.segerapay.common.auth;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * PHASE 1 ONLY: hard-coded demo accounts, one per role.
 * Phase 2 replaces this with the User table + BCrypt (User Management module).
 */
@Component
public class DemoUsers {

    /** Same password for every demo account. Not a real credential. */
    public static final String DEMO_PASSWORD = "demo123";

    private final List<SessionUser> users = List.of(
            new SessionUser("U001", "Nur Aisyah Ahmad", "customer@segerapay.test", Role.CUSTOMER),
            new SessionUser("U002", "Farid Hakim", "claims@segerapay.test", Role.CLAIMS_OFFICER),
            new SessionUser("U003", "Chong Kar Wai", "finance@segerapay.test", Role.FINANCE_OFFICER),
            new SessionUser("U004", "Ravi Kumar", "admin@segerapay.test", Role.ADMIN)
    );

    public Optional<SessionUser> authenticate(String email, String password) {
        if (email == null || !DEMO_PASSWORD.equals(password)) {
            return Optional.empty();
        }
        return users.stream().filter(u -> u.email().equalsIgnoreCase(email.trim())).findFirst();
    }

    public List<SessionUser> all() {
        return users;
    }
}
