package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Order History and Order Details (route=account/order & account/order.info).
 */
public class OrderHistoryPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator ORDER_ROWS;
    private final Locator EMPTY_MESSAGE;
    private final Locator ORDER_INFO_CONTENT;
    private final Locator REORDER_BUTTON;
    private final Locator RETURN_BUTTON;
    private final Locator CONTINUE_BUTTON;

    public OrderHistoryPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        ORDER_ROWS = page.locator("#content table tbody tr");
        EMPTY_MESSAGE = page.locator("#content > p");
        ORDER_INFO_CONTENT = page.locator("#content");
        REORDER_BUTTON = page.locator("#content a[href*='route=account/order.reorder']").first();
        RETURN_BUTTON = page.locator("#content a[href*='route=account/returns.add']").first();
        CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary").last();
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getEmptyMessageLocator() {
        return EMPTY_MESSAGE;
    }

    public Locator getOrderInfoContentLocator() {
        return ORDER_INFO_CONTENT;
    }

    public Locator getReorderButtonLocator() {
        return REORDER_BUTTON;
    }

    public Locator getReturnButtonLocator() {
        return RETURN_BUTTON;
    }

    public int getOrderCount() {
        return elements.getCount(ORDER_ROWS);
    }

    public String getFirstOrderStatus() {
        return elements.getText(ORDER_ROWS.first().locator("td").nth(3)).trim();
    }

    public void viewFirstOrder() {
        Log.info("Clicking View button on latest order");
        elements.click(ORDER_ROWS.first().locator("a.btn.btn-info"));
    }

    public void clickContinue() {
        elements.click(CONTINUE_BUTTON);
    }
}
