package com.segerapay.payout;

import java.math.BigDecimal;

/**
 * PHASE 1 dummy customer + policy data. Phase 2: comes from the User table (Yousra)
 * and the Policy table (Arnob). bankChangedDaysAgo comes from Tanzid's bank account module.
 */
public record DemoCustomer(String name, String email, String policyNo, String policyName,
                           BigDecimal coverage, int bankChangedDaysAgo) {}
