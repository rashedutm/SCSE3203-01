package com.segerapay.user;

import com.segerapay.common.auth.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTests {

    private final UserService userService = new UserService();

    @Test
    void registersAndAuthenticatesCustomer() {
        UserAccount user = userService.registerCustomer(
                "Alex Example", "Alex@segerapay.test", "+60120000000", "password123");

        assertEquals(Role.CUSTOMER, user.role());
        assertEquals("alex@segerapay.test", user.email());
        assertTrue(userService.authenticate("ALEX@segerapay.test", "password123").isPresent());
    }

    @Test
    void rejectsDuplicateEmailAndShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> userService.registerCustomer(
                "Another Customer", "CUSTOMER@segerapay.test", "+60120000000", "password123"));
        assertThrows(IllegalArgumentException.class, () -> userService.registerCustomer(
                "Alex Example", "alex@segerapay.test", "+60120000000", "short"));
    }

    @Test
    void updatesProfilePasswordAndSearchResults() {
        UserAccount customer = userService.updateProfile(
                "customer@segerapay.test", "Updated Customer", "+60129999999");

        assertEquals("Updated Customer", customer.name());
        assertEquals(1, userService.searchUsers("UPDATED", Role.CUSTOMER).size());

        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(
                customer.email(), "wrong", "new-password"));
        userService.changePassword(customer.email(), UserService.DEFAULT_PASSWORD, "new-password");
        assertTrue(userService.authenticate(customer.email(), "new-password").isPresent());
        assertFalse(userService.authenticate(customer.email(), UserService.DEFAULT_PASSWORD).isPresent());
    }

    @Test
    void createsStaffChangesRoleAndTogglesActiveStatus() {
        UserAccount staff = userService.createStaff(
                "New Finance User", "new.finance@segerapay.test", "+60121111111", Role.FINANCE_OFFICER);

        assertEquals(UserService.DEFAULT_PASSWORD, staff.password());
        assertThrows(IllegalArgumentException.class, () -> userService.createStaff(
                "Customer", "new.customer@segerapay.test", "+60122222222", Role.CUSTOMER));

        UserAccount customer = userService.changeRole(staff.id(), Role.CUSTOMER);
        assertEquals(Role.CUSTOMER, customer.role());
        assertFalse(userService.toggleActive(staff.id()).active());
        assertFalse(userService.authenticate(staff.email(), UserService.DEFAULT_PASSWORD).isPresent());
    }
}
