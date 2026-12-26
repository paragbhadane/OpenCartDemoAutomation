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
 * Page Object for the OpenCart 4.x My Wishlist Page.
 * Reads live table rows into ProductItem / Map lists for validation against TestContext.
 */
public class WishlistPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator WISHLIST_CONTAINER;
    private final Locator WISHLIST_ROWS;
    private final Locator EMPTY_WISHLIST_MESSAGE;
    private final Locator CONTINUE_BUTTON;

    public WishlistPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        WISHLIST_CONTAINER = page.locator("#wishlist");
        WISHLIST_ROWS = page.locator("#wishlist table.table.table-bordered tbody tr");
        EMPTY_WISHLIST_MESSAGE = page.locator("#wishlist p");
        CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getEmptyWishlistMessageLocator() {
        return EMPTY_WISHLIST_MESSAGE;
    }

    public int getRowCount() {
        return elements.getCount(WISHLIST_ROWS);
    }

    private Locator getRowForProduct(String productName) {
        return WISHLIST_ROWS.filter(new Locator.FilterOptions().setHas(
                page.locator("td:nth-child(2) a").filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(productName) + "\\s*$")))));
    }

    /**
     * Reads all rows in the Wishlist table as ProductItem records.
     */
    public List<ProductItem> getWishlistItems() {
        List<ProductItem> items = new ArrayList<>();
        int count = getRowCount();
        for (int i = 0; i < count; i++) {
            Locator row = WISHLIST_ROWS.nth(i);
            String name = row.locator("td").nth(1).locator("a").first().innerText().trim();
            String unitPrice = row.locator("td").nth(4).innerText().trim();
            items.add(new ProductItem(name, 1, unitPrice));
        }
        return items;
    }

    /**
     * Returns all Wishlist items as a List of Maps matching TestContext.getWishlistMapList().
     */
    public List<Map<String, String>> getWishlistItemsAsMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : getWishlistItems()) {
            list.add(item.toMap());
        }
        return list;
    }

    public void addToCartFromWishlist(String productName) {
        Log.info("Moving product from Wishlist to Cart: " + productName);
        Locator row = getRowForProduct(productName).first();
        elements.click(row.locator("button[formaction*='route=checkout/cart.add']"));
        page.locator("#alert .alert").first().waitFor();
    }

    public void removeFromWishlist(String productName) {
        Log.info("Removing product from Wishlist: " + productName);
        Locator row = getRowForProduct(productName).first();
        elements.click(row.locator("button[formaction*='route=account/wishlist.remove']"));
        elements.waitForHidden(row);
    }

    public void clickContinue() {
        elements.click(CONTINUE_BUTTON);
    }
}
