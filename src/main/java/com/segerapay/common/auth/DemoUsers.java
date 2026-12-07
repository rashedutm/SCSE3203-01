package com.segerapay.common.auth;

import com.segerapay.user.UserService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Demo account list for the login page; credentials are checked by UserService.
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

    private final UserService userService;

    public DemoUsers(UserService userService) {
        this.userService = userService;
    }

    public Optional<SessionUser> authenticate(String email, String password) {
        return userService.authenticate(email, password)
                .map(user -> new SessionUser(user.id(), user.name(), user.email(), user.role()));
    }

    public List<SessionUser> all() {
        return users;
    }
}
