# SegeraPay – Phase 1 Team Guide

SegeraPay is the Etiqa Digital Payout (eMoney) eWallet, our SCSE3203 Special Topics Project at UTM (Sem 1 2026/2027).

> **Read this whole page before you start.** Everything you need for Phase 1 is here: what to build, how to set up, how to run, and how to submit your work.

---

## 1. What is Phase 1?

| | |
|---|---|
| **What** | A **clickable front end with dummy data**. Every screen of every module exists, looks real and links together. |
| **What is NOT needed** | Database, real login security, emails, Docker. Those are Phase 2. |
| **When** | Presentation in **Week 9 (7–13 Dec 2026)** |
| **Demo** | Each member demos **their own module live, for 2–3 minutes**. **Anyone absent gets no marks.** |

### Timeline

| Date | What |
|---|---|
| **Thu 3 Dec** | Everyone clones the repo and runs it (sections 3 and 4). Tell the group if anything fails. |
| **Thu 3 – Sat 5 Dec** | Build your own pages on your own branch (section 6). |
| **Sat 5 Dec, 11:59 pm** | **Deadline:** open your pull request (section 8). |
| **Sun 6 Dec** | Leader merges everything. We all click through every role together and fix problems. |
| **Before the presentation** | Each person rehearses their 2–3 minute demo (section 10). |

---

## 2. Who does what

| Member | Subsystem | Modules |
|---|---|---|
| **Yousra** | User, Security & Compliance | User Management · Security & eKYC · Reconciliation & Compliance |
| **MD Rashedur Rahman** (leader) | Payout Processing | Payout Management · Payout Approval & Disbursement · Fraud & Risk Detection — **done, use it as the example** |
| **Tanzid** | eWallet | eWallet & Transactions · Bank Account & Withdrawal · Notification Centre |
| **Arnob** | Policy & Reinvestment | Policy & Product Management · Reinvestment & Donation · Smart Reinvestment Advisor |

Your exact page list is in **section 6**.

---

## 3. One-time setup

1. **Install Java 21.** Download *Temurin 21* from https://adoptium.net and tick "Set JAVA_HOME" during install.
   Check it in a new terminal: `java -version` should show `21`.
2. **Install Git.** Get it from https://git-scm.com.
3. **Install VS Code** and these two extensions:
   - *Extension Pack for Java* (Microsoft)
   - *Spring Boot Extension Pack* (VMware)
4. **Clone the repo.** Open a terminal in the folder where you keep projects:
   ```powershell
   git clone https://github.com/rashedutm/SCSE3203-01.git
   cd SCSE3203-01
   code .
   ```

You do **not** need to install Maven. The project comes with `mvnw`, which downloads it automatically.

---

## 4. Run the app

In the VS Code terminal, inside the project folder:

```powershell
.\mvnw spring-boot:run
```

- Wait for `Started SegerapayApplication`. The first run takes a few minutes while it downloads libraries.
- Open **http://localhost:8080**.
- To stop it, press `Ctrl + C` in the terminal.
- You can also open `SegerapayApplication.java` and click **Run** above `main`.

**Live reload:** changes to HTML and CSS show up when you refresh the browser. After changing Java code, stop and run again.

**The dummy data resets every time the app restarts.** That is normal in Phase 1.

### Demo accounts

All accounts use the password **`demo123`**. You can also click an account on the login page to fill it in.

| Role | Email |
|---|---|
| Customer | customer@segerapay.test |
| Claims Officer | claims@segerapay.test |
| Finance Officer | finance@segerapay.test |
| Administrator | admin@segerapay.test |

### If something goes wrong

| Problem | Fix |
|---|---|
| `Port 8080 was already in use` | Another copy is still running. Close the other terminal, or restart the PC. |
| `java is not recognized` / wrong version | Reinstall Temurin 21 with "Set JAVA_HOME" ticked, then open a **new** terminal. |
| `Ambiguous mapping` on start | You added a page but did not remove its URL from `PlaceholderController.java` (section 7, step 2). |
| Page looks unstyled | Bootstrap, the icons and Chart.js load from the internet. Check your connection. |
| Error page after your change | Read the **first** red error in the terminal. It names the template file and line number. |

---

## 5. How the project is organised

```
src/main/java/com/segerapay/
├── common/                  SHARED – ask the leader before changing
│   ├── auth/                login, roles, AccessRules (who can open which URL)
│   ├── layout/              NavigationMenu (the sidebar for each role)
│   └── web/                 dashboards, PlaceholderController ("coming soon" pages)
├── payout/                  Rashedur – the finished example module
├── user/                    Yousra  (create this folder)
├── wallet/                  Tanzid  (create this folder)
└── policy/                  Arnob   (create this folder)

src/main/resources/
├── templates/
│   ├── layout/base.html     the shared header + sidebar + footer – never copy it
│   ├── fragments/ui.html    ready-made badges, money format, page header
│   ├── dashboard/           the 4 role dashboards
│   ├── payout/              Rashedur's pages
│   ├── user/  wallet/  policy/   ← your pages go in your own folder
└── static/css/app.css       shared styles – add yours at the bottom under your name
```

**Look at `payout/` before you start.** It shows every pattern you need: a controller, a dummy-data service, a list page, a form with validation, a detail page, and charts.

---

## 6. Your Phase 1 tasks

Each page should look finished, use **dummy data**, and link to the other pages. The sidebar links already exist and currently show "coming soon". Your job is to replace them with real pages.

Tick items off in your pull request description when you finish.

### Yousra – User, Security & Compliance

Package `com.segerapay.user` · templates in `templates/user/`

**User Management**
- [ ] **Register** (`/register`) – a customer sign-up form with name, email, phone, password and confirm password. Validate the email format and require a password of at least 8 characters.
- [ ] **My Profile** (`/profile`) – view and edit your own details, plus a "Change password" form. All roles can open it.
- [ ] **Manage Users** (`/admin/users`, Admin):
  - a user list with search and a role filter
  - "Create staff account" with a role dropdown
  - edit role
  - deactivate and activate

**Security & eKYC**
- [ ] **OTP page** (`/otp`) – a 6-digit code screen shown after login, with a "Resend code" link. In Phase 1 any code works.
- [ ] **eKYC Verification** (`/ekyc`, Customer) – a form for IC number, full name and address, plus a document upload field (it doesn't need to save the file). Show the current status: Not submitted, Pending, Verified or Rejected.
- [ ] **eKYC Reviews** (`/ekyc/reviews`, Claims Officer) – a list of submissions. A detail page shows the submitted details and Approve and Reject buttons with remarks.

**Reconciliation & Compliance**
- [ ] **Reconciliation** (`/reconciliation`, Finance and Admin):
  - summary cards: approved payouts vs wallet credits, and withdrawals vs processed requests
  - a table of **exceptions**, for example "approved payout with no matching credit"
- [ ] **Audit Log** (`/admin/audit-log`, Admin) – a table of who did what and when, with filters for user, action and date.
- [ ] **BNM Report** (`/admin/bnm-report`, Admin) – pick a period, then show summary totals in a table and a chart, with a "Print" button.

**Notes**
- `/register` and `/otp` must open **without logging in**. Add them to `excludePathPatterns` in `common/web/WebConfig.java`.
- Add a "Create an account" link on `templates/auth/login.html`.

### Tanzid – eWallet

Package `com.segerapay.wallet` · templates in `templates/wallet/`

**eWallet & Transactions**
- [x] **My Wallet** (`/wallet`, Customer):
  - a balance card
  - buttons for Withdraw, Reinvest and Donate
  - a transaction history table (date, description, credit or debit, balance) with a type filter
  - credits from payouts should use references like `PO-2026-1001`

**Bank Account & Withdrawal**
- [x] **Bank Accounts** (`/wallet/bank-accounts`, Customer) – a list of linked accounts, an "Add bank account" form (bank dropdown, account number, holder name) and Remove.
- [x] **Withdraw** (`/wallet/withdraw`, Customer) – choose a linked account and an amount, then a confirm step and a success page. Show an error if the amount is more than the balance.
- [x] **Withdrawal Requests** (`/withdrawals`, Finance Officer) – a list of customer withdrawal requests with Process and Reject buttons, plus remarks.

**Notification Centre**
- [x] **Notifications** (`/notifications`, all roles) – a list of messages such as "Payout PO-2026-1001 credited RM 4,850.00", with read and unread states and "Mark all as read".
- [ ] *(Optional)* A bell icon with an unread count in the top bar of `layout/base.html`. Tell the leader before you edit it.

**Also:** [x] replaced the **DEMO** wallet numbers on `dashboard/customer.html` and `dashboard/finance.html` with values from the wallet service.

**Tanzid implementation and demo actions**

- Added in-memory wallet balances and transaction history with payout references; payout approvals credit the wallet and create a notification.
- Customers can link/remove bank accounts, review and submit a withdrawal, and see the request status. Requested funds are reserved from the available balance; rejected requests return the funds to the wallet.
- Finance Officers can process or reject pending withdrawals with remarks. All roles can view notifications and mark one or all as read.
- Demo flow: sign in as `customer@segerapay.test`, open **My Wallet**, add/remove a bank account, submit a withdrawal and review its status; then sign in as `finance@segerapay.test` to process or reject a request and review notifications.
- Verification: `.\mvnw.cmd clean test` — all 3 tests passed.

### Arnob – Policy & Reinvestment

Package `com.segerapay.policy` · templates in `templates/policy/`

**Policy & Product Management**
- [x] **My Policies** (`/policies`, Customer) – policy cards (policy no., product, coverage, status). Clicking one opens a detail page (`/policies/{id}`).
- [x] **Products** (`/admin/products`, Admin) – a list of reinvestment products (name, type, expected return, minimum amount) with Add, Edit and Deactivate.
- [x] **Charities** (`/admin/charities`, Admin) – a list with Add, Edit and Deactivate.

**Reinvestment & Donation**
- [x] **Reinvest** (`/reinvest`, Customer) – pay an existing policy premium or purchase a new investment policy from an active product, then confirm and receive a success record.
- [x] **Donate** (`/donate`, Customer) – choose an approved charity and an amount, then confirm and receive a printable donation receipt.

**Smart Reinvestment Advisor**
- [x] **Smart Advisor** (`/advisor`, Customer):
  - a recommendation based on the idle balance, for example "Move RM 3,000 into X"
  - the reason for the recommendation
  - a Chart.js chart comparing projected growth
  - a "Reinvest now" button that goes to `/reinvest`

**Also:** [x] replaced the **DEMO** Active policies number, eWallet balance and Smart advice card on `dashboard/customer.html` with service data. `/policies/{id}` is already Customer-only, because `AccessRules` covers everything under `/policies`.

### Rashedur (leader)
- [x] Project skeleton, shared layout, login, role sidebar, dashboards
- [x] Payout Management, Approval & Disbursement, Fraud & Risk pages
- [ ] Review and merge everyone's pull requests
- [ ] Run the full click-through on 6 Dec

---

## 7. How to add a page (step by step)

**Example:** Tanzid adds **My Wallet** at `/wallet`.

**Step 1 – Remove the placeholder.** In `common/web/PlaceholderController.java`, delete `"/wallet"` from the list. If you skip this, the app won't start ("Ambiguous mapping").

**Step 2 – Create a dummy-data service.** In your package, for example `wallet/WalletService.java`:
```java
@Service
public class WalletService {
    public BigDecimal getBalance(String email) { return new BigDecimal("4970.00"); }
    public List<WalletTransaction> getHistory(String email) { return List.of( /* dummy rows */ ); }
}
```
Use Java objects and lists. In Phase 2 we replace the lists with the database, so the controller and HTML don't change.

**Step 3 – Create one controller per module,** for example `wallet/WalletController.java`:
```java
@Controller
public class WalletController {
    private final WalletService walletService;
    public WalletController(WalletService walletService) { this.walletService = walletService; }

    @GetMapping("/wallet")
    public String myWallet(HttpSession session, Model model) {
        SessionUser user = CurrentUser.get(session);          // the logged-in user
        model.addAttribute("balance", walletService.getBalance(user.email()));
        model.addAttribute("transactions", walletService.getHistory(user.email()));
        return "wallet/my-wallet";                            // templates/wallet/my-wallet.html
    }
}
```

**Step 4 – Create the template** `templates/wallet/my-wallet.html`. Always start from this shell. It adds the header, sidebar and footer for you:
```html
<!DOCTYPE html>
<html lang="en" xmlns:th="http://www.thymeleaf.org"
      th:replace="~{layout/base :: layout(~{::title}, ~{::main})}">
<head><title>My Wallet · SegeraPay</title></head>
<body>
<main>
    <div class="page-header">
        <div>
            <h1>My Wallet</h1>
            <p class="text-muted mb-0">Your balance and transactions.</p>
        </div>
    </div>
    <!-- your content: use Bootstrap cards, tables, forms -->
</main>
</body>
</html>
```

**Step 5 – Check access.** Make sure the URL has the right roles in `common/auth/AccessRules.java`.

**Step 6 – Add sidebar links** (only if you add a new page that isn't in the menu yet) in your own section of `common/layout/NavigationMenu.java`. Icon names come from https://icons.getbootstrap.com.

**Step 7 – Test as every role.** Your page should work for the right role and show **403 Access denied** for the others.

### Ready-made pieces you can use

| Need | Use |
|---|---|
| Logged-in user (Java) | `CurrentUser.get(session)` |
| Allow an action only for one role | `CurrentUser.require(session, Role.FINANCE_OFFICER)` |
| Logged-in user (HTML) | `${currentUser.name}`, `${currentUser.role.name()}` |
| Green/red message after a form | `flash.addFlashAttribute("success", "Saved!")` or `"error"` – the layout shows it |
| Money format | `<span th:replace="~{fragments/ui :: money(${amount})}"></span>` → `RM 1,234.00` |
| Mark a fake number on a dashboard | `<span class="demo-tag">DEMO</span>` |
| Form validation | `@NotBlank`, `@DecimalMin` etc. – see `payout/PayoutForm.java` and `payout/form.html` |
| Charts | Chart.js is already loaded – see `payout/fraud-alerts.html` |
| Icons | `<i class="bi bi-wallet2"></i>` |
| Layout and components | Bootstrap 5 classes: `card`, `table`, `btn btn-primary`, `form-control`, `row`/`col-md-6` |

---

## 8. Git workflow (do exactly this)

**Never push straight to `main`.** Your own branch is already created for you:

| Member | Branch |
|---|---|
| Yousra | `yousra` |
| Tanzid | `tanzid` |
| Arnob | `arnob` |

Work **only** on your own branch. The examples below use `tanzid`; replace it with your own name.

```powershell
# 1. Start (once): switch to your branch
git fetch
git checkout tanzid

# 2. While working: save and upload your progress often
git add .
git commit -m "Add My Wallet page with dummy transactions"
git push

# 3. If main changed while you worked, bring it into your branch
git checkout main
git pull
git checkout tanzid
git merge main
```

Before you run `git commit`, check that you are on your branch. `git branch` marks the current branch with `*`.

**When you're done:**
1. Go to the repo on GitHub and click **Compare & pull request** (base: `main`, compare: your branch).
2. Paste your section 6 checklist into the description and tick what is done.
3. Add a screenshot or two.
4. The leader reviews and merges it. Don't merge your own pull request.

---

## 9. Team rules

1. **Use the shared layout.** Never make your own header, sidebar or footer.
2. **Stay in your own folders.** Use `com.segerapay.<yours>` and `templates/<yours>/`.
3. **Shared files are small edits only.** For `NavigationMenu`, `AccessRules`, `PlaceholderController`, `WebConfig` and `app.css`, edit only your own lines or section. For anything bigger in `common/` or `layout/base.html`, ask the leader first.
4. **One controller per module.** Use clear names like `WalletController` and `BankAccountController`.
5. **Dummy data stays in a `@Service`,** not in the HTML and not in the controller.
6. **The app must start without errors** before you open a pull request.
7. **No real personal data.** Use fake names, `.test` emails and fake IC or account numbers.
8. **No database, Docker or extra libraries** in Phase 1. If you think you need one, ask first.
9. **Stuck for more than 30 minutes?** Ask in the group chat with a screenshot of the error.

---

## 10. Demo day (2–3 minutes each)

**Before the presentation:**
- Pull the final `main` and run it.
- Log in as the role you need.
- Practise your click path at least twice.

**Suggested structure:**
1. Say your name, subsystem and three modules (15 seconds).
2. Show each module's main screen and do one action, for example submit a form and show the result (about 40 seconds per module).
3. Mention what Phase 2 adds: a real database, plus your module's rules.

**Example – the Payout Processing flow:**
- **Customer:** Submit a Claim, then Track Payouts.
- **Claims Officer:** Verify & send for approval.
- **Finance Officer:** open the Approval Queue, review a high-risk payout and approve it.
- **Finance Officer:** open Fraud Alerts.
- **Admin:** open Risk Rules.

**Restart the app just before presenting** so the dummy data is fresh.

---

## 11. Phase 2 preview (not now)

- MySQL with Spring Data JPA (the dummy lists become repositories)
- BCrypt passwords and email OTP with Spring Mail
- `@Transactional` approve-and-credit through the real wallet ledger
- Docker Compose for the app and MySQL
- GitHub for CI/CD
