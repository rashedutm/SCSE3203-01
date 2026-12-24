package com.segerapay.user;

import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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

    @Autowired
    private EkycService ekycService;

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
                .andExpect(redirectedUrl("/otp"));

        SessionUser pendingUser = (SessionUser) session.getAttribute("pendingUser");
        assertEquals(email, pendingUser.email());
        assertNull(session.getAttribute(SessionUser.SESSION_KEY));

        mockMvc.perform(get("/otp").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("user/otp"));

        mockMvc.perform(post("/otp").session(session).param("code", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/otp"));
        assertNull(session.getAttribute(SessionUser.SESSION_KEY));

        mockMvc.perform(post("/otp").session(session).param("code", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(Role.CUSTOMER.getHomeUrl()));

        SessionUser loggedIn = (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        assertEquals(email, loggedIn.email());
        assertNull(session.getAttribute("pendingUser"));
    }

    @Test
    void otpRequiresPendingUserAndResendSupportsGetAndPost() throws Exception {
        mockMvc.perform(get("/otp"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/otp/resend"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/otp"))
                .andExpect(flash().attribute("success",
                        "A new 6-digit verification code has been sent to your email."));

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("pendingUser",
                new SessionUser("U900", "Pending User", uniqueEmail("pending"), Role.CUSTOMER));
        mockMvc.perform(post("/otp/resend").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/otp"))
                .andExpect(flash().attribute("success",
                        "A new 6-digit verification code has been sent to your email."));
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

    @Test
    void customerCanSubmitEkycAndClaimsOfficerCanReviewIt() throws Exception {
        String customerEmail = uniqueEmail("ekyc-customer");
        MockHttpSession customerSession = sessionFor(
                new SessionUser("U901", "eKYC Customer", customerEmail, Role.CUSTOMER));

        mockMvc.perform(get("/ekyc").session(customerSession))
                .andExpect(status().isOk())
                .andExpect(view().name("user/ekyc"));

        MockMultipartFile document = new MockMultipartFile(
                "document", "identity-card.png", "image/png", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/ekyc")
                        .file(document)
                        .session(customerSession)
                        .param("fullName", "eKYC Customer")
                        .param("icNumber", "990512-01-5432")
                        .param("address", "10 Jalan Example, Kuala Lumpur"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ekyc"))
                .andExpect(flash().attributeExists("success"));

        EkycSubmission submission = ekycService.getByCustomerEmail(customerEmail).orElseThrow();
        assertEquals("Pending", submission.status());
        assertEquals("identity-card.png", submission.documentName());

        MockHttpSession claimsSession = sessionFor(
                new SessionUser("U002", "Farid Hakim", "claims@segerapay.test", Role.CLAIMS_OFFICER));
        mockMvc.perform(get("/ekyc/reviews").session(claimsSession))
                .andExpect(status().isOk())
                .andExpect(view().name("user/ekyc-reviews"));
        mockMvc.perform(post("/ekyc/reviews/EKYC001")
                        .session(claimsSession)
                        .param("decision", "approve"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ekyc/reviews/EKYC001"))
                .andExpect(flash().attributeExists("error"));
        assertEquals("Not submitted", ekycService.getById("EKYC001").orElseThrow().status());

        mockMvc.perform(get("/ekyc/reviews/{id}", submission.id()).session(claimsSession))
                .andExpect(status().isOk())
                .andExpect(view().name("user/ekyc-review-detail"));

        mockMvc.perform(post("/ekyc/reviews/{id}", submission.id())
                        .session(claimsSession)
                        .param("decision", "approve")
                        .param("remarks", "Identity verified."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ekyc/reviews"));
        EkycSubmission reviewed = ekycService.getById(submission.id()).orElseThrow();
        assertEquals("Verified", reviewed.status());
        assertEquals("Identity verified.", reviewed.remarks());

        mockMvc.perform(post("/ekyc/reviews/{id}", submission.id())
                        .session(claimsSession)
                        .param("decision", "reject")
                        .param("remarks", "Please upload a clearer image."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ekyc/reviews"));
        assertEquals("Rejected", ekycService.getById(submission.id()).orElseThrow().status());
    }

    private MockHttpSession sessionFor(UserAccount account) {
        return sessionFor(new SessionUser(account.id(), account.name(), account.email(), account.role()));
    }

    private MockHttpSession sessionFor(SessionUser user) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUser.SESSION_KEY, user);
        return session;
    }

    private String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@segerapay.test";
    }
}
