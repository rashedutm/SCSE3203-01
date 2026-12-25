package com.segerapay;

import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import com.segerapay.policy.Charity;
import com.segerapay.policy.CharityService;
import com.segerapay.policy.ProductService;
import com.segerapay.policy.ReinvestmentProduct;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PolicyCatalogueTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductService productService;

    @Autowired
    private CharityService charityService;

    @Test
    void customerPolicyCatalogueEnforcesOwnership() throws Exception {
        MockHttpSession customer = session(Role.CUSTOMER);
        mockMvc.perform(get("/policies").session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Etiqa Family Takaful Secure")))
                .andExpect(content().string(containsString("Etiqa MediShield Plus")))
                .andExpect(content().string(not(containsString("Etiqa Essential Life"))));

        mockMvc.perform(get("/policies/POL-2026-1001").session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Coverage highlights")));
        mockMvc.perform(get("/policies/POL-2026-2044").session(customer))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/policies/UNKNOWN").session(customer))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/policies"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void adminCataloguePagesRenderAndFilter() throws Exception {
        MockHttpSession admin = session(Role.ADMIN);
        mockMvc.perform(get("/admin/products").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amanah Balanced Fund")))
                .andExpect(content().string(containsString("Legacy Savings Plan")));
        mockMvc.perform(get("/admin/products").session(admin).param("q", "Amanah").param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amanah Balanced Fund")))
                .andExpect(content().string(not(containsString("Shariah Growth Opportunities"))));
        mockMvc.perform(get("/admin/products/new").session(admin)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/products/PRD-001/edit").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amanah Balanced Fund")));

        mockMvc.perform(get("/admin/charities").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pendidikan Harapan")))
                .andExpect(content().string(containsString("Rumah Kasih")));
        mockMvc.perform(get("/admin/charities").session(admin).param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rumah Kasih")))
                .andExpect(content().string(not(containsString("Pendidikan Harapan"))));
        mockMvc.perform(get("/admin/charities/new").session(admin)).andExpect(status().isOk());
        mockMvc.perform(get("/admin/charities/CHA-001/edit").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pendidikan Harapan")));
    }

    @Test
    void adminCataloguesRejectOtherRoles() throws Exception {
        MockHttpSession customer = session(Role.CUSTOMER);
        mockMvc.perform(get("/admin/products").session(customer)).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/charities").session(customer)).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/products/PRD-001/deactivate").session(customer)).andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/charities/CHA-001/deactivate").session(customer)).andExpect(status().isForbidden());
    }

    @Test
    void productManagementValidatesAndSupportsAllActions() throws Exception {
        MockHttpSession admin = session(Role.ADMIN);
        mockMvc.perform(post("/admin/products/new").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please enter a product name")));

        mockMvc.perform(post("/admin/products/new").session(admin)
                        .param("name", "Test Balanced Product")
                        .param("type", "BALANCED")
                        .param("expectedReturn", "4.25")
                        .param("minimumAmount", "600.00")
                        .param("riskLevel", "MODERATE")
                        .param("description", "Balanced test portfolio"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/products"));

        ReinvestmentProduct product = productService.findAll().stream()
                .filter(p -> p.getName().equals("Test Balanced Product")).findFirst().orElseThrow();
        assertTrue(product.isActive());

        mockMvc.perform(post("/admin/products/{id}/edit", product.getId()).session(admin)
                        .param("name", "Updated Income Product")
                        .param("type", "INCOME")
                        .param("expectedReturn", "5.25")
                        .param("minimumAmount", "750.00")
                        .param("riskLevel", "LOW")
                        .param("description", "Updated test portfolio"))
                .andExpect(status().is3xxRedirection());
        assertEquals("Updated Income Product", product.getName());
        assertEquals("5.25", product.getExpectedReturn().toPlainString());

        mockMvc.perform(post("/admin/products/{id}/deactivate", product.getId()).session(admin))
                .andExpect(status().is3xxRedirection());
        assertFalse(product.isActive());
        mockMvc.perform(post("/admin/products/{id}/activate", product.getId()).session(admin))
                .andExpect(status().is3xxRedirection());
        assertTrue(product.isActive());
    }

    @Test
    void charityManagementValidatesAndSupportsAllActions() throws Exception {
        MockHttpSession admin = session(Role.ADMIN);
        mockMvc.perform(post("/admin/charities/new").session(admin))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please enter a charity name")));

        mockMvc.perform(post("/admin/charities/new").session(admin)
                        .param("name", "Test Community Charity")
                        .param("registrationNumber", "ROS-TEST-001")
                        .param("category", "Community Welfare")
                        .param("location", "Kuala Lumpur")
                        .param("description", "Test community support programme"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/charities"));

        Charity charity = charityService.findAll().stream()
                .filter(c -> c.getName().equals("Test Community Charity")).findFirst().orElseThrow();
        assertTrue(charity.isActive());

        mockMvc.perform(post("/admin/charities/{id}/edit", charity.getId()).session(admin)
                        .param("name", "Updated Education Charity")
                        .param("registrationNumber", "ROS-TEST-002")
                        .param("category", "Education")
                        .param("location", "Johor Bahru")
                        .param("description", "Updated education support programme"))
                .andExpect(status().is3xxRedirection());
        assertEquals("Updated Education Charity", charity.getName());
        assertEquals("Education", charity.getCategory());

        mockMvc.perform(post("/admin/charities/{id}/deactivate", charity.getId()).session(admin))
                .andExpect(status().is3xxRedirection());
        assertFalse(charity.isActive());
        mockMvc.perform(post("/admin/charities/{id}/activate", charity.getId()).session(admin))
                .andExpect(status().is3xxRedirection());
        assertTrue(charity.isActive());
    }

    private MockHttpSession session(Role role) {
        String email = role == Role.CUSTOMER ? "customer@segerapay.test" : role.name().toLowerCase() + "@segerapay.test";
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUser.SESSION_KEY, new SessionUser("test-" + role, "Test User", email, role));
        return session;
    }
}
