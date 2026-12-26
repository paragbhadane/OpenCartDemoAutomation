package com.opencart.pages;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.models.ProductItem;
import com.opencart.utils.Log;

/**
 * Page Object for the OpenCart 4.x Shopping Cart Page.
 * Reads live table rows into ProductItem / Map lists for validation against TestContext.
 */
public class CartPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator CART_CONTAINER;
    private final Locator CART_TABLE_ROWS;
    private final Locator CHECKOUT_TOTAL_ROWS;
    private final Locator CHECKOUT_BUTTON;
    private final Locator CONTINUE_SHOPPING_BUTTON;
    private final Locator EMPTY_CART_MESSAGE;
    private final Locator EMPTY_CONTINUE_BUTTON;

    public CartPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        CART_CONTAINER = page.locator("#shopping-cart");
        CART_TABLE_ROWS = page.locator("#shopping-cart table.table.table-bordered tbody tr");
        CHECKOUT_TOTAL_ROWS = page.locator("tfoot#checkout-total tr");
        CHECKOUT_BUTTON = page.locator("#content a[href*='route=checkout/checkout'].btn.btn-primary");
        CONTINUE_SHOPPING_BUTTON = page.locator("#content a[href*='route=common/home'].btn.btn-light");
        EMPTY_CART_MESSAGE = page.locator("#content > p");
        EMPTY_CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getCartContainerLocator() {
        return CART_CONTAINER;
    }

    public Locator getEmptyCartMessageLocator() {
        return EMPTY_CART_MESSAGE;
    }

    public int getRowCount() {
        return elements.getCount(CART_TABLE_ROWS);
    }

    private Locator getRowForProduct(String productName) {
        return CART_TABLE_ROWS.filter(new Locator.FilterOptions().setHas(
                page.locator("td:nth-child(2) a").filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(productName) + "\\s*$")))));
    }

    /**
     * Reads all rows in the Shopping Cart table as ProductItem records
     * (name, quantity, unitPrice, totalPrice).
     */
    public List<ProductItem> getCartItems() {
        List<ProductItem> items = new ArrayList<>();
        int count = getRowCount();
        for (int i = 0; i < count; i++) {
            Locator row = CART_TABLE_ROWS.nth(i);
            String name = row.locator("td").nth(1).locator("a").first().innerText().trim();
            int qty = Integer.parseInt(row.locator("td").nth(3).locator("input[name='quantity']").inputValue().trim());
            String unitPrice = row.locator("td").nth(4).innerText().trim();
            String totalPrice = row.locator("td").nth(5).innerText().trim();
            items.add(new ProductItem(
                    name,
                    qty,
                    ProductItem.parsePrice(unitPrice),
                    ProductItem.parsePrice(totalPrice)));
        }
        return items;
    }

    /**
     * Returns all Shopping Cart table items as a List of Maps matching TestContext.getCartMapList().
     */
    public List<Map<String, String>> getCartItemsAsMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : getCartItems()) {
            list.add(item.toMap());
        }
        return list;
    }

    /**
     * Returns Shopping Cart items with core fields (productName, quantity, unitPrice).
     */
    public List<Map<String, String>> getCartItemsAsBasicMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : getCartItems()) {
            list.add(item.toBasicMap());
        }
        return list;
    }

    public void updateQuantity(String productName, int newQuantity) {
        Log.info("Updating cart quantity for " + productName + " to " + newQuantity);
        Locator row = getRowForProduct(productName).first();
        Locator qtyInput = row.locator("input[name='quantity']");
        Locator updateBtn = row.locator("button[formaction*='route=checkout/cart.edit']");
        elements.enterText(qtyInput, String.valueOf(newQuantity));
        elements.click(updateBtn);
        page.locator("#alert .alert").first().waitFor();
        page.waitForCondition(() -> {
            Locator updatedInput = getRowForProduct(productName).first().locator("input[name='quantity']");
            return updatedInput.count() > 0
                    && String.valueOf(newQuantity).equals(updatedInput.inputValue().trim());
        });
    }

    public void removeProduct(String productName) {
        Log.info("Removing product from cart: " + productName);
        Locator row = getRowForProduct(productName).first();
        Locator removeBtn = row.locator("button[formaction*='route=checkout/cart.remove']");
        elements.click(removeBtn);
        elements.waitForHidden(row);
    }

    /**
     * Submits a raw quantity string (including 0, negative, or non-numeric values) to test
     * OpenCart's cart quantity validation/removal behavior.
     */
    public void updateQuantityRaw(String productName, String rawQuantity) {
        Log.info("Submitting raw cart quantity '" + rawQuantity + "' for " + productName);
        Locator row = getRowForProduct(productName).first();
        elements.enterText(row.locator("input[name='quantity']"), rawQuantity);
        elements.click(row.locator("button[formaction*='route=checkout/cart.edit']"));
        elements.waitForHidden(row);
    }

    public Locator getPageDangerAlertLocator() {
        return page.locator("#content .alert.alert-danger, .container > .alert.alert-danger").first();
    }

    public boolean hasStockWarningMarker(String productName) {
        Locator marker = getRowForProduct(productName).first().locator("span.text-danger");
        return marker.count() > 0 && marker.innerText().contains("***");
    }

    public void applyCoupon(String couponCode) {
        Log.info("Applying coupon code: " + couponCode);
        Locator toggle = page.locator("button.accordion-button[data-bs-target='#collapse-coupon']");
        if ("true".equalsIgnoreCase(toggle.getAttribute("aria-expanded")) == false) {
            elements.click(toggle);
        }
        elements.enterText(page.locator("#input-coupon"), couponCode);
        elements.click(page.locator("#form-coupon button[type='submit']"));
    }

    public void applyGiftVoucher(String voucherCode) {
        Log.info("Applying gift certificate code: " + voucherCode);
        Locator toggle = page.locator("button.accordion-button[data-bs-target='#collapse-voucher']");
        if ("true".equalsIgnoreCase(toggle.getAttribute("aria-expanded")) == false) {
            elements.click(toggle);
        }
        elements.enterText(page.locator("#input-voucher"), voucherCode);
        elements.click(page.locator("#form-voucher button[type='submit']"));
    }

    public String getTotalValueByLabel(String label) {
        Locator row = CHECKOUT_TOTAL_ROWS.filter(new Locator.FilterOptions().setHas(
                page.locator("td").filter(new Locator.FilterOptions().setHasText(
                        java.util.regex.Pattern.compile("^\\s*" + escapeRegex(label) + "\\s*$"))))).first();
        return elements.getText(row.locator("td").last()).trim();
    }

    public void clickCheckout() {
        Log.info("Clicking Checkout button on Shopping Cart page");
        elements.click(CHECKOUT_BUTTON);
    }

    public void clickContinueShopping() {
        elements.click(CONTINUE_SHOPPING_BUTTON);
    }

    public void clickEmptyContinue() {
        elements.click(EMPTY_CONTINUE_BUTTON);
    }
}
