package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;

/**
 * Page Object for OpenCart Information, Site Map, Brands, Specials, and Gift Certificate pages.
 */
public class InformationPage extends BasePage {

    private final Locator H1_HEADING;
    private final Locator H2_HEADING;
    private final Locator CONTENT_CONTAINER;

    public InformationPage(Page page) {
        super(page);
        H1_HEADING = page.locator("#content h1").first();
        H2_HEADING = page.locator("#content h2").first();
        CONTENT_CONTAINER = page.locator("#content");
    }

    public Locator getHeadingLocator(String headingTag) {
        if ("h2".equalsIgnoreCase(headingTag)) {
            return H2_HEADING;
        }
        return H1_HEADING;
    }

    public Locator getContentLocator() {
        return CONTENT_CONTAINER;
    }
}
