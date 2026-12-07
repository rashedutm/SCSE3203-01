package com.segerapay.user;

import com.segerapay.common.auth.Role;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UserService {

    public static final String DEFAULT_PASSWORD = "demo123";

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final List<UserAccount> users = new ArrayList<>();
    private int nextUserNumber = 8;

    public UserService() {
        users.add(new UserAccount("U001", "Nur Aisyah Ahmad", "customer@segerapay.test",
                "+60123456789", Role.CUSTOMER, true, DEFAULT_PASSWORD));
        users.add(new UserAccount("U002", "Farid Hakim", "claims@segerapay.test",
                "+60123456780", Role.CLAIMS_OFFICER, true, DEFAULT_PASSWORD));
        users.add(new UserAccount("U003", "Chong Kar Wai", "finance@segerapay.test",
                "+60123456781", Role.FINANCE_OFFICER, true, DEFAULT_PASSWORD));
        users.add(new UserAccount("U004", "Ravi Kumar", "admin@segerapay.test",
                "+60123456782", Role.ADMIN, true, DEFAULT_PASSWORD));
        users.add(new UserAccount("U005", "Siti Aminah", "siti.aminah@segerapay.test",
                "+60123456783", Role.CUSTOMER, true, DEFAULT_PASSWORD));
        users.add(new UserAccount("U006", "Daniel Tan", "daniel.tan@segerapay.test",
                "+60123456784", Role.CLAIMS_OFFICER, true, DEFAULT_PASSWORD));
        users.add(new UserAccount("U007", "Mei Ling", "mei.ling@segerapay.test",
                "+60123456785", Role.FINANCE_OFFICER, true, DEFAULT_PASSWORD));
    }

    public synchronized UserAccount registerCustomer(String name, String email, String phone, String password) {
        validatePassword(password);
        return addUser(name, email, phone, Role.CUSTOMER, password);
    }

    public synchronized Optional<UserAccount> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        String normalizedEmail = email.trim();
        return users.stream()
                .filter(user -> user.email().equalsIgnoreCase(normalizedEmail))
                .findFirst();
    }

    public synchronized Optional<UserAccount> authenticate(String email, String password) {
        if (password == null) {
            return Optional.empty();
        }
        return findByEmail(email)
                .filter(UserAccount::active)
                .filter(user -> user.password().equals(password));
    }

    public synchronized UserAccount updateProfile(String email, String name, String phone) {
        UserAccount user = findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User account was not found."));
        UserAccount updated = new UserAccount(user.id(), requireText(name, "Name"),
                user.email(), requireText(phone, "Phone"), user.role(), user.active(), user.password());
        replace(updated);
        return updated;
    }

    public synchronized void changePassword(String email, String currentPassword, String newPassword) {
        UserAccount user = findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User account was not found."));
        if (currentPassword == null || !user.password().equals(currentPassword)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        validatePassword(newPassword);
        replace(new UserAccount(user.id(), user.name(), user.email(), user.phone(),
                user.role(), user.active(), newPassword));
    }

    public synchronized List<UserAccount> searchUsers(String keyword, Role role) {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return users.stream()
                .filter(user -> role == null || user.role() == role)
                .filter(user -> query.isEmpty()
                        || user.name().toLowerCase(Locale.ROOT).contains(query)
                        || user.email().toLowerCase(Locale.ROOT).contains(query)
                        || user.phone().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public synchronized UserAccount createStaff(String name, String email, String phone, Role role) {
        if (role == null || role == Role.CUSTOMER) {
            throw new IllegalArgumentException("Choose a staff role.");
        }
        return addUser(name, email, phone, role, DEFAULT_PASSWORD);
    }

    public synchronized UserAccount changeRole(String id, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Choose a role.");
        }
        UserAccount user = findById(id);
        UserAccount updated = new UserAccount(user.id(), user.name(), user.email(), user.phone(),
                role, user.active(), user.password());
        replace(updated);
        return updated;
    }

    public synchronized UserAccount toggleActive(String id) {
        UserAccount user = findById(id);
        UserAccount updated = new UserAccount(user.id(), user.name(), user.email(), user.phone(),
                user.role(), !user.active(), user.password());
        replace(updated);
        return updated;
    }

    private UserAccount addUser(String name, String email, String phone, Role role, String password) {
        String normalizedEmail = normalizeEmail(email);
        if (findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("An account with that email already exists.");
        }

        UserAccount user = new UserAccount(nextId(), requireText(name, "Name"), normalizedEmail,
                requireText(phone, "Phone"), role, true, password);
        users.add(user);
        return user;
    }

    private String normalizeEmail(String email) {
        String normalizedEmail = requireText(email, "Email").toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        return normalizedEmail;
    }

    private String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
    }

    private String nextId() {
        return "U" + String.format(Locale.ROOT, "%03d", nextUserNumber++);
    }

    private UserAccount findById(String id) {
        return users.stream()
                .filter(user -> user.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("User account was not found."));
    }

    private void replace(UserAccount updated) {
        int index = users.indexOf(findById(updated.id()));
        users.set(index, updated);
    }
}
