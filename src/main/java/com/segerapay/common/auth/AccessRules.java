package com.segerapay.common.auth;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Which roles may open which URL prefix. The LONGEST matching prefix wins.
 * A URL with no matching rule is open to any logged-in user.
 *
 * TEAM: when you add pages, add a rule for your URL prefix here.
 */
public final class AccessRules {

    private static final Set<Role> STAFF = EnumSet.of(Role.CLAIMS_OFFICER, Role.FINANCE_OFFICER, Role.ADMIN);

    private static final Map<String, Set<Role>> RULES = new LinkedHashMap<>();

    static {
        // ----- Role home areas -----
        RULES.put("/customer", EnumSet.of(Role.CUSTOMER));
        RULES.put("/claims", EnumSet.of(Role.CLAIMS_OFFICER));
        RULES.put("/finance", EnumSet.of(Role.FINANCE_OFFICER));
        RULES.put("/admin", EnumSet.of(Role.ADMIN));

        // ----- Payout Processing (MD Rashedur Rahman) -----
        RULES.put("/my-payouts", EnumSet.of(Role.CUSTOMER));
        RULES.put("/payouts", STAFF);
        RULES.put("/payouts/new", EnumSet.of(Role.CLAIMS_OFFICER));
        RULES.put("/payouts/approvals", EnumSet.of(Role.FINANCE_OFFICER));
        RULES.put("/payouts/disbursements", EnumSet.of(Role.FINANCE_OFFICER, Role.ADMIN));
        RULES.put("/payouts/fraud", EnumSet.of(Role.FINANCE_OFFICER, Role.ADMIN));
        RULES.put("/payouts/fraud/rules", EnumSet.of(Role.ADMIN));

        // ----- User, Security & Compliance (Yousra) -----
        RULES.put("/ekyc", EnumSet.of(Role.CUSTOMER));
        RULES.put("/ekyc/reviews", EnumSet.of(Role.CLAIMS_OFFICER));
        RULES.put("/reconciliation", EnumSet.of(Role.FINANCE_OFFICER, Role.ADMIN));

        // ----- eWallet (Tanzid) -----
        RULES.put("/wallet", EnumSet.of(Role.CUSTOMER));
        RULES.put("/withdrawals", EnumSet.of(Role.FINANCE_OFFICER));

        // ----- Policy & Reinvestment (Arnob) -----
        RULES.put("/policies", EnumSet.of(Role.CUSTOMER));
        RULES.put("/reinvest", EnumSet.of(Role.CUSTOMER));
        RULES.put("/donate", EnumSet.of(Role.CUSTOMER));
        RULES.put("/advisor", EnumSet.of(Role.CUSTOMER));
    }

    private AccessRules() {}

    public static boolean isAllowed(String path, Role role) {
        String bestPrefix = null;
        for (String prefix : RULES.keySet()) {
            boolean matches = path.equals(prefix) || path.startsWith(prefix + "/");
            if (matches && (bestPrefix == null || prefix.length() > bestPrefix.length())) {
                bestPrefix = prefix;
            }
        }
        return bestPrefix == null || RULES.get(bestPrefix).contains(role);
    }
}
