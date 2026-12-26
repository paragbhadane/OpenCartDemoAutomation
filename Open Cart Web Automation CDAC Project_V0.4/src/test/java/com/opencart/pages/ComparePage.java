package com.opencart.pages;

import java.util.ArrayList;
import java.util.List;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.exceptions.ElementActionException;
import com.opencart.utils.Log;

/**
 * Page Object for the OpenCart 4.x Product Comparison Page.
 * Locates product columns by header index to avoid OpenCart 4's duplicate #button-confirm ID.
 */
public class ComparePage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator COMPARE_TABLE;
    private final Locator PRODUCT_ROW_CELLS;
    private final Locator EMPTY_COMPARE_MESSAGE;
    private final Locator CONTINUE_BUTTON;

    public ComparePage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        COMPARE_TABLE = page.locator("#content table.table.table-bordered");
        PRODUCT_ROW_CELLS = page.locator("#content table.table.table-bordered tbody").first()
                .locator("tr").first().locator("td");
        EMPTY_COMPARE_MESSAGE = page.locator("#content > p");
        CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getCompareTableLocator() {
        return COMPARE_TABLE;
    }

    public Locator getEmptyCompareMessageLocator() {
        return EMPTY_COMPARE_MESSAGE;
    }

    public List<String> getComparedProductNames() {
        List<String> names = new ArrayList<>();
        int count = elements.getCount(PRODUCT_ROW_CELLS);
        for (int i = 1; i < count; i++) {
            names.add(PRODUCT_ROW_CELLS.nth(i).innerText().trim());
        }
        return names;
    }

    private int findProductColumnIndex(String productName) {
        int count = elements.getCount(PRODUCT_ROW_CELLS);
        for (int i = 1; i < count; i++) {
            String cellName = PRODUCT_ROW_CELLS.nth(i).innerText().trim();
            if (cellName.equalsIgnoreCase(productName)) {
                return i;
            }
        }
        throw new ElementActionException(
                "Product '" + productName + "' not found in Product Comparison table");
    }

    public void addToCart(String productName) {
        int colIdx = findProductColumnIndex(productName);
        Log.info("Adding compared product to cart: " + productName);
        Locator addBtn = COMPARE_TABLE.locator("tbody").last()
                .locator("tr").last()
                .locator("td").nth(colIdx)
                .locator("form[action*='route=checkout/cart.add'] button[type='submit']");
        elements.click(addBtn);
    }

    public void removeProduct(String productName) {
        int colIdx = findProductColumnIndex(productName);
        Log.info("Removing product from comparison: " + productName);
        Locator removeLink = COMPARE_TABLE.locator("tbody").last()
                .locator("tr").last()
                .locator("td").nth(colIdx)
                .locator("a[href*='remove=']");
        elements.click(removeLink);
    }

    public void clickContinue() {
        elements.click(CONTINUE_BUTTON);
    }
}
