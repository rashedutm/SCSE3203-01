package com.segerapay;

import com.segerapay.common.auth.Role;
import com.segerapay.common.auth.SessionUser;
import com.segerapay.policy.AdvisorService;
import com.segerapay.policy.Donation;
import com.segerapay.policy.DonationService;
import com.segerapay.policy.InsurancePolicy;
import com.segerapay.policy.PolicyService;
import com.segerapay.policy.Reinvestment;
import com.segerapay.policy.ReinvestmentService;
import com.segerapay.wallet.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PolicyFlowTests {
    private static final String CUSTOMER = "customer@segerapay.test";

    @Autowired private MockMvc mockMvc;
    @Autowired private WalletService walletService;
    @Autowired private PolicyService policyService;
    @Autowired private ReinvestmentService reinvestmentService;
    @Autowired private DonationService donationService;
    @Autowired private AdvisorService advisorService;

    @Test
    void premiumPaymentFlowDebitsWalletAndUpdatesPolicy() throws Exception {
        MockHttpSession customer = customerSession(CUSTOMER);
        BigDecimal opening = walletService.getBalance(CUSTOMER);
        LocalDate previousPayment = policyService.findById("POL-2026-1001").orElseThrow().nextPaymentDate();

        mockMvc.perform(post("/reinvest/confirm").session(customer)
                        .param("type", "PREMIUM_PAYMENT").param("policyId", "POL-2026-1001").param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Review reinvestment")))
                .andExpect(content().string(containsString("Etiqa Family Takaful Secure")));
        mockMvc.perform(post("/reinvest/complete").session(customer)
                        .param("type", "PREMIUM_PAYMENT").param("policyId", "POL-2026-1001").param("amount", "100.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/reinvest/success/*"));

        Reinvestment payment = reinvestmentService.findByCustomer(CUSTOMER).get(0);
        assertEquals(opening.subtract(new BigDecimal("100.00")), walletService.getBalance(CUSTOMER));
        assertEquals(previousPayment.plusYears(1), policyService.findById("POL-2026-1001").orElseThrow().nextPaymentDate());
        mockMvc.perform(get("/reinvest/success/{id}", payment.id()).session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Premium payment complete")));
        mockMvc.perform(get("/reinvest/success/{id}", payment.id()).session(customerSession("other@segerapay.test")))
                .andExpect(status().isForbidden());
    }

    @Test
    void newPolicyPurchaseFlowCreatesOwnedInvestmentPolicy() throws Exception {
        MockHttpSession customer = customerSession(CUSTOMER);
        BigDecimal opening = walletService.getBalance(CUSTOMER);

        mockMvc.perform(post("/reinvest/confirm").session(customer)
                        .param("type", "NEW_POLICY").param("productId", "PRD-001").param("amount", "600.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Amanah Balanced Fund")));
        mockMvc.perform(post("/reinvest/complete").session(customer)
                        .param("type", "NEW_POLICY").param("productId", "PRD-001").param("amount", "600.00"))
                .andExpect(status().is3xxRedirection());

        Reinvestment purchase = reinvestmentService.findByCustomer(CUSTOMER).get(0);
        InsurancePolicy policy = policyService.findById(purchase.targetId()).orElseThrow();
        assertTrue(policy.investmentPlan());
        assertEquals(new BigDecimal("600.00"), policy.investmentValue());
        assertEquals(opening.subtract(new BigDecimal("600.00")), walletService.getBalance(CUSTOMER));
        mockMvc.perform(get("/policies/{id}", policy.id()).session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Investment value")));
        mockMvc.perform(get("/reinvest").session(customer).param("productId", "PRD-001").param("amount", "600.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"600.00\"")));
    }

    @Test
    void donationFlowCreatesProtectedPrintableReceipt() throws Exception {
        MockHttpSession customer = customerSession(CUSTOMER);
        BigDecimal opening = walletService.getBalance(CUSTOMER);

        mockMvc.perform(post("/donate/confirm").session(customer)
                        .param("charityId", "CHA-001").param("amount", "50.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pendidikan Harapan")));
        mockMvc.perform(post("/donate/complete").session(customer)
                        .param("charityId", "CHA-001").param("amount", "50.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/donate/receipt/*"));

        Donation donation = donationService.findByCustomer(CUSTOMER).get(0);
        assertEquals(opening.subtract(new BigDecimal("50.00")), walletService.getBalance(CUSTOMER));
        assertEquals("ROS-2020-001234", donation.charityRegistrationNumber());
        mockMvc.perform(get("/donate/receipt/{id}", donation.receiptNumber()).session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Official donation receipt")))
                .andExpect(content().string(containsString("Print receipt")));
        mockMvc.perform(get("/donate").session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(donation.receiptNumber())));
        mockMvc.perform(get("/donate/receipt/{id}", donation.receiptNumber()).session(customerSession("other@segerapay.test")))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidAndOverBalanceCompletionsDoNotDebitWallet() throws Exception {
        MockHttpSession customer = customerSession(CUSTOMER);
        BigDecimal opening = walletService.getBalance(CUSTOMER);

        mockMvc.perform(post("/reinvest/complete").session(customer)
                        .param("type", "NEW_POLICY").param("productId", "PRD-001").param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("requires a minimum investment")));
        mockMvc.perform(post("/reinvest/complete").session(customer)
                        .param("type", "NEW_POLICY").param("productId", "PRD-004").param("amount", "500.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("not active")));
        mockMvc.perform(post("/reinvest/complete").session(customer)
                        .param("type", "PREMIUM_PAYMENT").param("policyId", "POL-2026-2044").param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("your own policies")));
        mockMvc.perform(post("/reinvest/complete").session(customer)
                        .param("type", "NEW_POLICY").param("productId", "PRD-001").param("amount", "99999.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("exceeds your available")));

        mockMvc.perform(post("/donate/complete").session(customer)
                        .param("charityId", "CHA-004").param("amount", "50.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("not currently approved")));
        mockMvc.perform(post("/donate/complete").session(customer)
                        .param("charityId", "CHA-001").param("amount", "99999.00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("exceeds your available")));
        assertEquals(opening, walletService.getBalance(CUSTOMER));
    }

    @Test
    void advisorAndDashboardUseCurrentWalletData() throws Exception {
        MockHttpSession customer = customerSession(CUSTOMER);
        mockMvc.perform(get("/advisor").session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Five-year growth comparison")))
                .andExpect(content().string(containsString(advisorService.recommend(CUSTOMER).product().getName())));
        mockMvc.perform(get("/customer/dashboard").session(customer))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Smart advice")))
                .andExpect(content().string(containsString("eWallet balance")));

        MockHttpSession admin = new MockHttpSession();
        admin.setAttribute(SessionUser.SESSION_KEY, new SessionUser("admin", "Admin", "admin@segerapay.test", Role.ADMIN));
        mockMvc.perform(get("/advisor").session(admin)).andExpect(status().isForbidden());
        mockMvc.perform(get("/donate").session(admin)).andExpect(status().isForbidden());
        mockMvc.perform(get("/reinvest").session(admin)).andExpect(status().isForbidden());
    }

    private MockHttpSession customerSession(String email) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUser.SESSION_KEY, new SessionUser("customer-" + email, "Test Customer", email, Role.CUSTOMER));
        return session;
    }
}
