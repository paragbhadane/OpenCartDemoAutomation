package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Newsletter Subscription Page (route=account/newsletter).
 */
public class NewsletterPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator NEWSLETTER_SWITCH;
    private final Locator CONTINUE_BUTTON;
    private final Locator BACK_BUTTON;

    public NewsletterPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        NEWSLETTER_SWITCH = page.locator("#input-newsletter");
        CONTINUE_BUTTON = page.locator("#content form button[type='submit']").first();
        BACK_BUTTON = page.locator("#content a.btn.btn-light");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public boolean isSubscribed() {
        return elements.isSelected(NEWSLETTER_SWITCH);
    }

    public void setSubscription(boolean subscribe) {
        Log.info("Setting newsletter subscription to: " + subscribe);
        if (subscribe) {
            elements.check(NEWSLETTER_SWITCH);
        } else {
            elements.uncheck(NEWSLETTER_SWITCH);
        }
        elements.click(CONTINUE_BUTTON);
    }

    public void clickBack() {
        elements.click(BACK_BUTTON);
    }
}
