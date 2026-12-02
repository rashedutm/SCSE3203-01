package com.segerapay.common.auth;

/**
 * The four user roles of SegeraPay (proposal section 6.0).
 * homeUrl is where the user lands after login.
 */
public enum Role {
    CUSTOMER("Customer", "/customer/dashboard"),
    CLAIMS_OFFICER("Claims Officer", "/claims/dashboard"),
    FINANCE_OFFICER("Finance Officer", "/finance/dashboard"),
    ADMIN("Administrator", "/admin/dashboard");

    private final String label;
    private final String homeUrl;

    Role(String label, String homeUrl) {
        this.label = label;
        this.homeUrl = homeUrl;
    }

    public String getLabel() { return label; }
    public String getHomeUrl() { return homeUrl; }
}
