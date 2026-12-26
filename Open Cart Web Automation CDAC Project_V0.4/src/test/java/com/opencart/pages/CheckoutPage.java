package com.opencart.pages;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.opencart.base.BasePage;
import com.opencart.exceptions.ElementActionException;
import com.opencart.models.ProductItem;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart 4.x Single-Page Checkout and Order Success pages.
 * Handles Guest and Logged-In address flows, Shipping & Payment Bootstrap modals,
 * order summary parsing into ProductItem/Map lists, and order confirmation.
 */
public class CheckoutPage extends BasePage {

    private static final Pattern CONFIRM_QTY_NAME_PATTERN =
            Pattern.compile("^(\\d+)x\\s+(.+)$");

    private final Locator PAGE_HEADING;
    private final Locator GUEST_RADIO;
    private final Locator REGISTER_RADIO;
    private final Locator GUEST_FIRST_NAME_INPUT;
    private final Locator GUEST_LAST_NAME_INPUT;
    private final Locator GUEST_EMAIL_INPUT;
    private final Locator SHIPPING_COMPANY_INPUT;
    private final Locator SHIPPING_ADDRESS_1_INPUT;
    private final Locator SHIPPING_ADDRESS_2_INPUT;
    private final Locator SHIPPING_CITY_INPUT;
    private final Locator SHIPPING_POSTCODE_INPUT;
    private final Locator SHIPPING_COUNTRY_SELECT;
    private final Locator SHIPPING_ZONE_SELECT;
    private final Locator GUEST_CONTINUE_BUTTON;

    private final Locator EXISTING_ADDRESS_RADIO;
    private final Locator NEW_ADDRESS_RADIO;
    private final Locator EXISTING_ADDRESS_SELECT;
    private final Locator LOGGED_IN_FIRST_NAME_INPUT;
    private final Locator LOGGED_IN_LAST_NAME_INPUT;
    private final Locator LOGGED_IN_ADDRESS_CONTINUE_BUTTON;

    private final Locator SHIPPING_FIRSTNAME_ERROR;
    private final Locator SHIPPING_ADDRESS1_ERROR;

    private final Locator CHOOSE_SHIPPING_METHOD_BUTTON;
    private final Locator SHIPPING_MODAL;
    private final Locator FLAT_RATE_SHIPPING_RADIO;
    private final Locator SHIPPING_METHOD_CONTINUE_BUTTON;

    private final Locator CHOOSE_PAYMENT_METHOD_BUTTON;
    private final Locator PAYMENT_MODAL;
    private final Locator COD_PAYMENT_RADIO;
    private final Locator PAYMENT_METHOD_CONTINUE_BUTTON;
    private final Locator PAYMENT_METHOD_ERROR;

    private final Locator COMMENT_TEXTAREA;
    private final Locator CONFIRM_SECTION;
    private final Locator CONFIRM_TABLE_ROWS;
    private final Locator CONFIRM_TOTAL_ROWS;
    private final Locator CONFIRM_ORDER_BUTTON;

    public CheckoutPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        GUEST_RADIO = page.locator("#input-guest");
        REGISTER_RADIO = page.locator("#input-register");
        GUEST_FIRST_NAME_INPUT = page.locator("#input-firstname");
        GUEST_LAST_NAME_INPUT = page.locator("#input-lastname");
        GUEST_EMAIL_INPUT = page.locator("#input-email");
        SHIPPING_COMPANY_INPUT = page.locator("#input-shipping-company");
        SHIPPING_ADDRESS_1_INPUT = page.locator("#input-shipping-address-1");
        SHIPPING_ADDRESS_2_INPUT = page.locator("#input-shipping-address-2");
        SHIPPING_CITY_INPUT = page.locator("#input-shipping-city");
        SHIPPING_POSTCODE_INPUT = page.locator("#input-shipping-postcode");
        SHIPPING_COUNTRY_SELECT = page.locator("#input-shipping-country");
        SHIPPING_ZONE_SELECT = page.locator("#input-shipping-zone");
        GUEST_CONTINUE_BUTTON = page.locator("#button-register");

        EXISTING_ADDRESS_RADIO = page.locator("#input-shipping-existing");
        NEW_ADDRESS_RADIO = page.locator("#input-shipping-new");
        EXISTING_ADDRESS_SELECT = page.locator("#input-shipping-address");
        LOGGED_IN_FIRST_NAME_INPUT = page.locator("#input-shipping-firstname");
        LOGGED_IN_LAST_NAME_INPUT = page.locator("#input-shipping-lastname");
        LOGGED_IN_ADDRESS_CONTINUE_BUTTON = page.locator("#button-shipping-address");

        SHIPPING_FIRSTNAME_ERROR = page.locator("#error-shipping-firstname");
        SHIPPING_ADDRESS1_ERROR = page.locator("#error-shipping-address-1");

        CHOOSE_SHIPPING_METHOD_BUTTON = page.locator("#button-shipping-methods");
        SHIPPING_MODAL = page.locator("#modal-shipping");
        FLAT_RATE_SHIPPING_RADIO = page.locator("#input-shipping-method-flat-flat");
        SHIPPING_METHOD_CONTINUE_BUTTON = page.locator("#button-shipping-method");

        CHOOSE_PAYMENT_METHOD_BUTTON = page.locator("#button-payment-methods");
        PAYMENT_MODAL = page.locator("#modal-payment");
        COD_PAYMENT_RADIO = page.locator("#input-payment-method-cod-cod");
        PAYMENT_METHOD_CONTINUE_BUTTON = page.locator("#button-payment-method");
        PAYMENT_METHOD_ERROR = page.locator("#error-payment-method");

        COMMENT_TEXTAREA = page.locator("#input-comment");
        CONFIRM_SECTION = page.locator("#checkout-confirm");
        CONFIRM_TABLE_ROWS = page.locator("#checkout-confirm table tbody tr");
        CONFIRM_TOTAL_ROWS = page.locator("#checkout-confirm table tfoot tr");
        CONFIRM_ORDER_BUTTON = page.locator("#checkout-payment button").filter(
                new Locator.FilterOptions().setHasText("Confirm Order"));
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getConfirmOrderButtonLocator() {
        return CONFIRM_ORDER_BUTTON;
    }

    public Locator getShippingFirstNameErrorLocator() {
        return SHIPPING_FIRSTNAME_ERROR;
    }

    public Locator getShippingAddress1ErrorLocator() {
        return SHIPPING_ADDRESS1_ERROR;
    }

    public Locator getPaymentMethodErrorLocator() {
        return PAYMENT_METHOD_ERROR;
    }

    public void selectGuestCheckout() {
        Log.info("Selecting Guest Checkout option");
        elements.selectRadio(GUEST_RADIO);
    }

    public void selectRegisterCheckout() {
        Log.info("Selecting Register Account Checkout option");
        elements.selectRadio(REGISTER_RADIO);
    }

    public void fillGuestDetailsAndSave(
            String firstName,
            String lastName,
            String email,
            String company,
            String address1,
            String address2,
            String city,
            String postcode,
            String countryId,
            String zoneId) {
        selectGuestCheckout();
        Log.info("Filling guest checkout personal and shipping details");
        elements.enterText(GUEST_FIRST_NAME_INPUT, firstName);
        elements.enterText(GUEST_LAST_NAME_INPUT, lastName);
        elements.enterText(GUEST_EMAIL_INPUT, email);
        fillSharedShippingAddressFields(company, address1, address2, city, postcode, countryId, zoneId);
        elements.click(GUEST_CONTINUE_BUTTON);
        page.locator("#alert .alert").first().waitFor();
    }

    public void fillLoggedInShippingAddress(
            String firstName,
            String lastName,
            String company,
            String address1,
            String address2,
            String city,
            String postcode,
            String countryId,
            String zoneId) {
        if (NEW_ADDRESS_RADIO.count() > 0 && NEW_ADDRESS_RADIO.isVisible()) {
            Log.info("Selecting 'I want to use a new address'");
            elements.selectRadio(NEW_ADDRESS_RADIO);
        }
        Log.info("Filling logged-in shipping address");
        elements.enterText(LOGGED_IN_FIRST_NAME_INPUT, firstName);
        elements.enterText(LOGGED_IN_LAST_NAME_INPUT, lastName);
        fillSharedShippingAddressFields(company, address1, address2, city, postcode, countryId, zoneId);
        elements.click(LOGGED_IN_ADDRESS_CONTINUE_BUTTON);
    }

    public void fillLoggedInShippingAddressAndSave(
            String firstName,
            String lastName,
            String company,
            String address1,
            String address2,
            String city,
            String postcode,
            String countryId,
            String zoneId) {
        fillLoggedInShippingAddress(
                firstName, lastName, company, address1, address2, city, postcode, countryId, zoneId);
        page.locator("#alert .alert").first().waitFor();
    }

    public void submitEmptyLoggedInShippingAddress() {
        if (NEW_ADDRESS_RADIO.count() > 0 && NEW_ADDRESS_RADIO.isVisible()) {
            elements.selectRadio(NEW_ADDRESS_RADIO);
        }
        Log.info("Submitting empty logged-in shipping address to verify validation");
        elements.click(LOGGED_IN_ADDRESS_CONTINUE_BUTTON);
    }

    public void useExistingAddressIfAvailable() {
        if (EXISTING_ADDRESS_RADIO.count() > 0 && EXISTING_ADDRESS_RADIO.isVisible()) {
            elements.selectRadio(EXISTING_ADDRESS_RADIO);
            elements.selectByIndex(EXISTING_ADDRESS_SELECT, 1);
        }
    }

    private void fillSharedShippingAddressFields(
            String company,
            String address1,
            String address2,
            String city,
            String postcode,
            String countryId,
            String zoneId) {
        if (company != null && !company.isEmpty()) {
            elements.enterText(SHIPPING_COMPANY_INPUT, company);
        }
        elements.enterText(SHIPPING_ADDRESS_1_INPUT, address1);
        if (address2 != null && !address2.isEmpty()) {
            elements.enterText(SHIPPING_ADDRESS_2_INPUT, address2);
        }
        elements.enterText(SHIPPING_CITY_INPUT, city);
        elements.enterText(SHIPPING_POSTCODE_INPUT, postcode);
        elements.selectByValue(SHIPPING_COUNTRY_SELECT, countryId);
        // Wait for OpenCart AJAX zone dropdown reload before selecting zone
        SHIPPING_ZONE_SELECT.locator("option[value='" + zoneId + "']").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        elements.selectByValue(SHIPPING_ZONE_SELECT, zoneId);
    }

    public void selectFlatRateShippingMethod() {
        Log.info("Selecting Flat Rate Shipping Method");
        elements.click(CHOOSE_SHIPPING_METHOD_BUTTON);
        elements.waitForVisible(SHIPPING_MODAL);
        elements.selectRadio(FLAT_RATE_SHIPPING_RADIO);
        elements.click(SHIPPING_METHOD_CONTINUE_BUTTON);
        elements.waitForHidden(SHIPPING_MODAL);
    }

    public void selectCashOnDeliveryPaymentMethod() {
        Log.info("Selecting Cash On Delivery Payment Method");
        elements.click(CHOOSE_PAYMENT_METHOD_BUTTON);
        elements.waitForVisible(PAYMENT_MODAL);
        elements.selectRadio(COD_PAYMENT_RADIO);
        elements.click(PAYMENT_METHOD_CONTINUE_BUTTON);
        elements.waitForHidden(PAYMENT_MODAL);
    }

    public void enterOrderComment(String comment) {
        if (comment != null && !comment.isEmpty()) {
            Log.info("Entering order comment");
            elements.enterText(COMMENT_TEXTAREA, comment);
        }
    }

    /**
     * Parses the Checkout Order Summary table (#checkout-confirm) into ProductItem records
     * so tests can assert exact parity against the Cart map list stored in TestContext.
     */
    public List<ProductItem> getOrderSummaryItems() {
        elements.waitForVisible(CONFIRM_SECTION);
        List<ProductItem> items = new ArrayList<>();
        int rowCount = elements.getCount(CONFIRM_TABLE_ROWS);
        for (int i = 0; i < rowCount; i++) {
            Locator row = CONFIRM_TABLE_ROWS.nth(i);
            int cellCount = row.locator("td").count();
            if (cellCount == 2) {
                String productCellText = row.locator("td").nth(0).innerText().trim();
                String firstLine = productCellText.split("\\R")[0].trim();
                Matcher matcher = CONFIRM_QTY_NAME_PATTERN.matcher(firstLine);
                if (!matcher.matches()) {
                    throw new ElementActionException(
                            "Unexpected checkout confirm row format: '" + firstLine + "'");
                }
                int qty = Integer.parseInt(matcher.group(1));
                String name = matcher.group(2).trim();
                BigDecimal total = ProductItem.parsePrice(row.locator("td").nth(1).innerText().trim());
                BigDecimal unit = qty > 0
                        ? total.divide(BigDecimal.valueOf(qty), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                items.add(new ProductItem(name, qty, unit, total));
            } else if (cellCount >= 5) {
                String name = row.locator("td").nth(0).locator("a").first().innerText().trim();
                int qty = Integer.parseInt(row.locator("td").nth(2).innerText().trim());
                BigDecimal unit = ProductItem.parsePrice(row.locator("td").nth(3).innerText().trim());
                BigDecimal total = ProductItem.parsePrice(row.locator("td").nth(4).innerText().trim());
                items.add(new ProductItem(name, qty, unit, total));
            }
        }
        return items;
    }

    /**
     * Returns Checkout Order Summary items as a List of Maps (productName, quantity, totalPrice)
     * matching TestContext.getCartCheckoutMapList().
     */
    public List<Map<String, String>> getOrderSummaryItemsAsMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : getOrderSummaryItems()) {
            list.add(item.toCheckoutSummaryMap());
        }
        return list;
    }

    public String getConfirmTotalByLabel(String label) {
        Locator row = CONFIRM_TOTAL_ROWS.filter(new Locator.FilterOptions().setHas(
                page.locator("td").filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(label) + "\\s*$"))))).first();
        return elements.getText(row.locator("td").last()).trim();
    }

    public void clickConfirmOrder() {
        Log.info("Confirming order");
        elements.waitForVisible(CONFIRM_ORDER_BUTTON);
        elements.click(CONFIRM_ORDER_BUTTON);
    }

    public Locator getShippingPostcodeErrorLocator() {
        return page.locator("#error-shipping-postcode");
    }

    public Locator getShippingCityErrorLocator() {
        return page.locator("#error-shipping-city");
    }

    public Locator getShippingZoneErrorLocator() {
        return page.locator("#error-shipping-zone");
    }

    public boolean hasPaymentTermsCheckbox() {
        return page.locator("#checkout-payment input[type='checkbox']").count() > 0;
    }

    public Locator getRegisterAgreeCheckboxLocator() {
        return page.locator("#input-register-agree");
    }
}
