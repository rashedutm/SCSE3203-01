package com.segerapay.user;

import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Test
    void customerCanRegisterAndLogIn() throws Exception {
        String email = uniqueEmail("new-customer");
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/register"));

        mockMvc.perform(post("/register")
                        .session(session)
                        .param("name", "New Customer")
                        .param("email", email)
                        .param("phone", "+60120000123")
                        .param("password", "customer-pass-1")
                        .param("confirmPassword", "customer-pass-1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("success"));

        mockMvc.perform(post("/login")
                        .session(session)
                        .param("email", email)
                        .param("password", "customer-pass-1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(Role.CUSTOMER.getHomeUrl()));

        SessionUser loggedIn = (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        assertEquals(email, loggedIn.email());
    }

    @Test
    void registrationRejectsInvalidEmailShortPasswordAndMismatch() throws Exception {
        mockMvc.perform(post("/register")
                        .param("name", "Invalid Customer")
                        .param("email", "not-an-email")
                        .param("phone", "+60120000123")
                        .param("password", "short")
                        .param("confirmPassword", "different"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/register"))
                .andExpect(model().attributeHasFieldErrors("form", "email", "password", "confirmPassword"));

        assertTrue(userService.findByEmail("not-an-email").isEmpty());
    }

    @Test
    void profileUpdatesSessionAndPassword() throws Exception {
        String email = uniqueEmail("profile-user");
        UserAccount account = userService.registerCustomer(
                "Profile User", email, "+60120000124", "initial-pass-1");
        MockHttpSession session = sessionFor(account);

        mockMvc.perform(get("/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("user/profile"));

        mockMvc.perform(post("/profile")
                        .session(session)
                        .param("name", "Updated Profile User")
                        .param("phone", "+60120000125"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        SessionUser updatedSession = (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        assertEquals("Updated Profile User", updatedSession.name());

        mockMvc.perform(post("/profile/password")
                        .session(session)
                        .param("currentPassword", "initial-pass-1")
                        .param("newPassword", "updated-pass-2")
                        .param("confirmPassword", "updated-pass-2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        assertTrue(userService.authenticate(email, "updated-pass-2").isPresent());
    }

    @Test
    void adminCanManageUsersAndOtherRolesCannotOpenAdminList() throws Exception {
        MockHttpSession adminSession = sessionFor(userService.findByEmail("admin@segerapay.test").orElseThrow());
        String staffEmail = uniqueEmail("staff-user");

        mockMvc.perform(get("/admin/users").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("user/admin-users"));

        mockMvc.perform(post("/admin/users/create")
                        .session(adminSession)
                        .param("name", "New Claims Staff")
                        .param("email", staffEmail)
                        .param("phone", "+60120000126")
                        .param("role", Role.CLAIMS_OFFICER.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        UserAccount staff = userService.findByEmail(staffEmail).orElseThrow();
        assertEquals(UserService.DEFAULT_PASSWORD, staff.password());

        mockMvc.perform(post("/admin/users/{id}/role", staff.id())
                        .session(adminSession)
                        .param("role", Role.FINANCE_OFFICER.name()))
                .andExpect(status().is3xxRedirection());
        assertEquals(Role.FINANCE_OFFICER, userService.findByEmail(staffEmail).orElseThrow().role());

        mockMvc.perform(post("/admin/users/{id}/toggle-status", staff.id()).session(adminSession))
                .andExpect(status().is3xxRedirection());
        assertFalse(userService.authenticate(staffEmail, UserService.DEFAULT_PASSWORD).isPresent());

        MockHttpSession customerSession =
                sessionFor(userService.findByEmail("customer@segerapay.test").orElseThrow());
        mockMvc.perform(get("/admin/users").session(customerSession))
                .andExpect(status().isForbidden());
    }

    private MockHttpSession sessionFor(UserAccount account) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUser.SESSION_KEY,
                new SessionUser(account.id(), account.name(), account.email(), account.role()));
        return session;
    }

    private String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@segerapay.test";
    }
}
