package com.segerapay.common.layout;

import com.segerapay.common.auth.Role;

import java.util.List;
import java.util.Optional;

/**
 * The role-based sidebar. Each role sees only its own sections.
 *
 * TEAM: to add a page to the sidebar, add a MenuItem in YOUR section below.
 * Owner names are shown on the "coming soon" placeholder pages.
 */
public final class NavigationMenu {

    private static final String PAYOUT = "MD Rashedur Rahman";
    private static final String SECURITY = "Yousra";
    private static final String WALLET = "Tanzid";
    private static final String POLICY = "Arnob";

    private NavigationMenu() {}

    public static List<MenuSection> forRole(Role role) {
        return switch (role) {
            case CUSTOMER -> List.of(
                    new MenuSection("Overview", null, List.of(
                            new MenuItem("Dashboard", "/customer/dashboard", "speedometer2"))),
                    new MenuSection("eWallet", WALLET, List.of(
                            new MenuItem("My Wallet", "/wallet", "wallet2"),
                            new MenuItem("Withdraw", "/wallet/withdraw", "box-arrow-up-right"),
                            new MenuItem("Bank Accounts", "/wallet/bank-accounts", "bank"),
                            new MenuItem("Notifications", "/notifications", "bell"))),
                    new MenuSection("My Payouts", PAYOUT, List.of(
                            new MenuItem("Track Payouts", "/my-payouts", "cash-coin"),
                            new MenuItem("Submit a Claim", "/my-payouts/new", "file-earmark-plus"))),
                    new MenuSection("Policy & Reinvestment", POLICY, List.of(
                            new MenuItem("My Policies", "/policies", "shield-check"),
                            new MenuItem("Reinvest", "/reinvest", "graph-up-arrow"),
                            new MenuItem("Donate", "/donate", "heart"),
                            new MenuItem("Smart Advisor", "/advisor", "lightbulb"))),
                    new MenuSection("Account", SECURITY, List.of(
                            new MenuItem("My Profile", "/profile", "person-circle"),
                            new MenuItem("eKYC Verification", "/ekyc", "person-badge"))));

            case CLAIMS_OFFICER -> List.of(
                    new MenuSection("Overview", null, List.of(
                            new MenuItem("Dashboard", "/claims/dashboard", "speedometer2"))),
                    new MenuSection("Payout Management", PAYOUT, List.of(
                            new MenuItem("All Payouts", "/payouts", "list-ul"),
                            new MenuItem("Create Payout", "/payouts/new", "plus-circle"),
                            new MenuItem("Payout Report", "/payouts/report", "bar-chart"))),
                    new MenuSection("Security & eKYC", SECURITY, List.of(
                            new MenuItem("eKYC Reviews", "/ekyc/reviews", "person-check"))),
                    new MenuSection("Notification Centre", WALLET, List.of(
                            new MenuItem("Notifications", "/notifications", "bell"))),
                    new MenuSection("Account", SECURITY, List.of(
                            new MenuItem("My Profile", "/profile", "person-circle"))));

            case FINANCE_OFFICER -> List.of(
                    new MenuSection("Overview", null, List.of(
                            new MenuItem("Dashboard", "/finance/dashboard", "speedometer2"))),
                    new MenuSection("Approval & Disbursement", PAYOUT, List.of(
                            new MenuItem("Approval Queue", "/payouts/approvals", "check2-square"),
                            new MenuItem("Disbursement Report", "/payouts/disbursements", "receipt"),
                            new MenuItem("All Payouts", "/payouts", "list-ul"))),
                    new MenuSection("Fraud & Risk", PAYOUT, List.of(
                            new MenuItem("Fraud Alerts", "/payouts/fraud", "exclamation-triangle"))),
                    new MenuSection("eWallet", WALLET, List.of(
                            new MenuItem("Withdrawal Requests", "/withdrawals", "arrow-left-right"),
                            new MenuItem("Notifications", "/notifications", "bell"))),
                    new MenuSection("Compliance", SECURITY, List.of(
                            new MenuItem("Reconciliation", "/reconciliation", "clipboard-data"))),
                    new MenuSection("Account", SECURITY, List.of(
                            new MenuItem("My Profile", "/profile", "person-circle"))));

            case ADMIN -> List.of(
                    new MenuSection("Overview", null, List.of(
                            new MenuItem("Dashboard", "/admin/dashboard", "speedometer2"))),
                    new MenuSection("Users & Compliance", SECURITY, List.of(
                            new MenuItem("Manage Users", "/admin/users", "people"),
                            new MenuItem("Audit Log", "/admin/audit-log", "journal-text"),
                            new MenuItem("BNM Report", "/admin/bnm-report", "file-earmark-bar-graph"),
                            new MenuItem("Reconciliation", "/reconciliation", "clipboard-data"))),
                    new MenuSection("Payouts & Risk", PAYOUT, List.of(
                            new MenuItem("All Payouts", "/payouts", "list-ul"),
                            new MenuItem("Payout Report", "/payouts/report", "bar-chart"),
                            new MenuItem("Disbursement Report", "/payouts/disbursements", "receipt"),
                            new MenuItem("Fraud Alerts", "/payouts/fraud", "exclamation-triangle"),
                            new MenuItem("Risk Rules", "/payouts/fraud/rules", "sliders"))),
                    new MenuSection("Notification Centre", WALLET, List.of(
                            new MenuItem("Notifications", "/notifications", "bell"))),
                    new MenuSection("Policy & Products", POLICY, List.of(
                            new MenuItem("Products", "/admin/products", "box-seam"),
                            new MenuItem("Charities", "/admin/charities", "heart"))));
        };
    }

    /** Finds which section (and owner) a URL belongs to, used by the placeholder page. */
    public static Optional<MenuSection> sectionOf(String url) {
        for (Role role : Role.values()) {
            for (MenuSection section : forRole(role)) {
                for (MenuItem item : section.items()) {
                    if (item.url().equals(url)) {
                        return Optional.of(new MenuSection(section.title(), section.owner(), List.of(item)));
                    }
                }
            }
        }
        return Optional.empty();
    }
}
