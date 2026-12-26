# Known Issues, Application Defects & Limitations

All issues documented below were directly observed during live exploration and test execution against OpenCart 4.0.2.3 at `http://127.0.0.1:8081/`.

---

## 1. Application Defects Observed in OpenCart 4.x

| ID | Module | Severity | Observed Behavior | Evidence / Notes |
|---|---|---|---|---|
| **APP-01** | Product Reviews (`route=product/review.write`) | High | Submitting a product review (valid, empty, or short) returns HTTP 200 HTML containing a PHP fatal/loader error (`Error: Could not load model Opencart\Catalog\Model\Product\Product! in /var/www/html/system/engine/loader.php on line 177`) instead of JSON. The UI shows no validation error and no confirmation. | Observed via browser inspection on `MacBook` (`product_id=43`). Test automation covers `#tab-review` UI controls (`ProductDetailsTest#verifyReviewTabControlsPresent`) without faking a passing submission test. |
| **APP-02** | Registration Password Length Validation (`route=account/register`) | Medium | Validation error message states `"Password must be between 4 and 20 characters!"`, yet the server accepts 21–40 character passwords and only triggers the error above 40 characters. | Verified live: 25-char password succeeded; 3-char and 45-char passwords triggered `#error-password`. |
| **APP-03** | Category Subcategory Heading & Breadcrumb (`route=product/category`) | Low | Navigating to subcategories `Mac` (`path=20_27`) and `PC` (`path=20_26`) displays `#content h2` = `"Desktops"` and breadcrumb `"Home > Desktops > Desktops"` instead of `"Mac"` or `"PC"`. | Verified live; tests verify `path=<id>` URL, active leaf sidebar item (`aside#column-left .list-group a.active`), and product/empty-state content. |
| **APP-04** | Shopping Cart Eco Tax Line Calculation (`route=checkout/cart`) | Medium | For `qty >= 2` (e.g., `2x MacBook` or `2x iPhone`), OpenCart includes `$2.00` Eco Tax once in the row `Unit Price` (`$602.00`) and once in the row `Total` (`$1,202.00` instead of `$1,204.00`), while adding the second `$2.00` inside the `Eco Tax (-2.00): $4.00` footer line. | Handled cleanly by `ProductItem` / `TestContext` (`getCartBasicMapList()` for PDP -> Cart parity and `getCartCheckoutMapList()` for Cart -> Checkout parity). |
| **APP-05** | Wishlist Add-to-Cart Header Counter (`route=account/wishlist`) | Low | Clicking `Add to Cart` on the Wishlist page shows the success alert and adds the item to the session cart, but `#header-cart` remains at `0 item(s) - $0.00` until navigation or reload. | Verified on `WishlistTest#verifyWishlistPersistenceMoveToCartAndEmptyState` by navigating to `route=checkout/cart` and asserting Cart Map parity. |
| **APP-06** | Specials Page Heading Tag (`route=product/special`) | Low | `Special Offers` uses `<h2>Special Offers</h2>` with no `<h1>`, unlike other storefront/info pages. | Handled in `InformationPage#getHeadingLocator(String headingTag)`. |

---

## 2. Environment Configuration & Uncovered / Limited Scenarios

1. **No Checkout Terms & Conditions Checkbox Configured**:
   - `#checkout-payment` contains only `#button-confirm` (`Confirm Order`); no T&C checkbox is enabled in the local OpenCart store settings. (`CheckoutTest#verifyCheckoutPaymentTermsAvailability` documents and asserts this state.)
2. **No Account Lockout After Repeated Invalid Logins**:
   - Tested 8 consecutive failed login attempts on a disposable user; OpenCart continued returning `"Warning: No match for E-Mail Address and/or Password."` without throttling/lockout.
3. **No Valid Promotional Coupon / Gift Voucher Codes Seeded**:
   - Invalid and empty coupon (`"INVALID99"`, `""`) and gift certificate (`"VOUCH99"`, `""`) submissions are automated; positive discount math is not tested because no active codes exist in the default catalog DB without modifying database state.
4. **No External Email Inbox Integration**:
   - Forgotten Password reset and Contact Us submissions are verified via OpenCart's confirmation redirects/banners (`Success: Your password has been successfully updated.` / `Your enquiry has been successfully sent to the store owner!`) rather than reading an external SMTP mailbox.
5. **HTML5 Native Email Constraint on Registration (`#input-email`)**:
   - `#form-register` lacks `novalidate`, so Chromium blocks `"invalid@"` natively via `:invalid` before JS runs; `"a@b"` bypasses Chromium's HTML5 pattern and reaches OpenCart's server-side `#error-email` validation. Both behaviors are tested in `RegistrationTest#verifyInvalidEmailFormats`.
6. **File Upload Option on `Apple Cinema 30"` (`product_id=42`)**:
   - Requires an uploaded file (`#input-option-222`); `ProductDetailsTest` verifies selecting radio/checkbox/text/dropdown options and asserts the missing required file option error `#error-option-222`.
