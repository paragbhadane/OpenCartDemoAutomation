# OpenCart 4.x Automation — Execution Summary

## 1. Execution Overview

| Metric | Complete Regression Suite (`testng.xml`) | Cross-Browser Suite (`crossbrowser-suite.xml`) |
|---|---|---|
| **Application Under Test** | OpenCart 4.0.2.3 (`http://127.0.0.1:8081/`) | OpenCart 4.0.2.3 (`http://127.0.0.1:8081/`) |
| **Browser / Mode** | Chrome (headed, `--start-maximized`) | Chromium, Firefox, WebKit (headless `1440x900`) |
| **Total Test Executions** | **109** | **84** (28 tests × 3 browsers) |
| **Passed** | **109** | **84** |
| **Failed** | **0** | **0** |
| **Errors** | **0** | **0** |
| **Skipped** | **0** | **0** |
| **Total Duration** | `429.9 s` (`07:18 min` Maven total) | `301.1 s` (`05:03 min` Maven total) |
| **Maven Build Result** | `BUILD SUCCESS` | `BUILD SUCCESS` |
| **Report Folder** | `reports/Execution_20261219_103329` | `reports/Execution_20261219_104113` |

---

## 2. Module-Wise Execution Results (`testng.xml` — 109 / 109 Passed)

| # | Module | Test Class | Executions | Passed | Failed | Skipped |
|---|---|---|---|---|---|---|
| 1 | Home Page | `com.opencart.tests.HomePageTest` | 6 | 6 | 0 | 0 |
| 2 | User Registration | `com.opencart.tests.RegistrationTest` | 10 | 10 | 0 | 0 |
| 3 | Login & Auth Security | `com.opencart.tests.LoginTest` | 8 | 8 | 0 | 0 |
| 4 | Logout & Session | `com.opencart.tests.LogoutTest` | 3 | 3 | 0 | 0 |
| 5 | Forgotten Password | `com.opencart.tests.ForgotPasswordTest` | 5 | 5 | 0 | 0 |
| 6 | Product Search | `com.opencart.tests.SearchTest` | 10 | 10 | 0 | 0 |
| 7 | Product Categories | `com.opencart.tests.CategoryTest` | 8 | 8 | 0 | 0 |
| 8 | Product Details | `com.opencart.tests.ProductDetailsTest` | 8 | 8 | 0 | 0 |
| 9 | Shopping Cart | `com.opencart.tests.ShoppingCartTest` | 13 | 13 | 0 | 0 |
| 10 | Wishlist | `com.opencart.tests.WishlistTest` | 3 | 3 | 0 | 0 |
| 11 | Product Comparison | `com.opencart.tests.ProductComparisonTest` | 4 | 4 | 0 | 0 |
| 12 | Checkout | `com.opencart.tests.CheckoutTest` | 5 | 5 | 0 | 0 |
| 13 | My Account | `com.opencart.tests.MyAccountTest` | 6 | 6 | 0 | 0 |
| 14 | Address Book | `com.opencart.tests.AddressBookTest` | 2 | 2 | 0 | 0 |
| 15 | Contact Us | `com.opencart.tests.ContactUsTest` | 3 | 3 | 0 | 0 |
| 16 | Navigation & Info Pages | `com.opencart.tests.NavigationTest` | 8 | 8 | 0 | 0 |
| 17 | End-to-End Workflows | `com.opencart.tests.EndToEndTest` | 7 | 7 | 0 | 0 |
| **Total** | **14 Functional Modules** | **17 Test Classes** | **109** | **109** | **0** | **0** |

---

## 3. Execution Breakdown by Test Classification

- **Positive test executions**: 66 (including 7 End-to-End workflows and 8 Information/Footer navigation tests)
- **Negative test executions**: 30 (including blank/invalid inputs, duplicate email, protected route redirects, invalid coupon/voucher, empty cart checkout, guest wishlist)
- **Boundary & Edge-case executions**: 10 (min/max name & password lengths, whitespace names, 1-char postcode, invalid/0/negative/alpha cart & PDP quantities, `99999` stock shortage, 4-product comparison cap, checkout T&C absence, Review UI check)
- **Mixed Positive + Negative multi-step CRUD/profile executions**: 3 (`MyAccountTest#verifyEditAccountPositiveAndValidation`, `MyAccountTest#verifyChangePasswordAndRelogin`, `AddressBookTest#verifyAddressBookCrudAndLastDeleteGuard`)
- **Blocked / External-Dependency Scenarios (Not Fake-Passed)**:
  - Product Review submission (`POST route=product/review.write`) — blocked by an OpenCart backend PHP loader error (documented in [KnownIssuesAndLimitations.md](KnownIssuesAndLimitations.md)).
  - Valid Coupon / Gift Voucher discount redemption — no active promotional codes seeded in the default local database.
  - External email delivery verification for Forgotten Password / Contact Us — verified via application confirmation banners/redirects without external inbox dependency.

---

## 4. Artifacts & Evidence Locations

- **ExtentReports HTML**: `reports/Execution_20261219_103329/ExtentReport.html`
- **Log4j2 Execution Log**: `reports/Execution_20261219_103329/automation.log`
- **Cross-Browser Report**: `reports/Execution_20261219_104113/ExtentReport.html`
- **Failure Screenshots & Traces**: Captured automatically on failure under `reports/Execution_<timestamp>/screenshots/` and `reports/Execution_<timestamp>/Traces/` (0 failure artifacts in the final clean runs).
- **TestNG / Surefire XML**: `target/surefire-reports/testng-results.xml`
