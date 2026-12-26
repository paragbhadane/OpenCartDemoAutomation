package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Contact Us form and confirmation page (route=information/contact).
 */
public class ContactUsPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator STORE_LOCATION_CARD;
    private final Locator NAME_INPUT;
    private final Locator EMAIL_INPUT;
    private final Locator ENQUIRY_TEXTAREA;
    private final Locator SUBMIT_BUTTON;
    private final Locator CONTINUE_BUTTON;
    private final Locator CONTENT_CONTAINER;

    private final Locator NAME_ERROR;
    private final Locator EMAIL_ERROR;
    private final Locator ENQUIRY_ERROR;

    public ContactUsPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        STORE_LOCATION_CARD = page.locator("#content .card").first();
        NAME_INPUT = page.locator("#input-name");
        EMAIL_INPUT = page.locator("#input-email");
        ENQUIRY_TEXTAREA = page.locator("#input-enquiry");
        SUBMIT_BUTTON = page.locator("#form-contact button[type='submit']");
        CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");
        CONTENT_CONTAINER = page.locator("#content");

        NAME_ERROR = page.locator("#error-name");
        EMAIL_ERROR = page.locator("#error-email");
        ENQUIRY_ERROR = page.locator("#error-enquiry");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getStoreLocationCardLocator() {
        return STORE_LOCATION_CARD;
    }

    public Locator getContentLocator() {
        return CONTENT_CONTAINER;
    }

    public Locator getNameErrorLocator() {
        return NAME_ERROR;
    }

    public Locator getEmailErrorLocator() {
        return EMAIL_ERROR;
    }

    public Locator getEnquiryErrorLocator() {
        return ENQUIRY_ERROR;
    }

    public void submitEnquiry(String name, String email, String enquiry) {
        Log.info("Submitting Contact Us enquiry");
        elements.enterText(NAME_INPUT, name);
        elements.enterText(EMAIL_INPUT, email);
        elements.enterText(ENQUIRY_TEXTAREA, enquiry);
        elements.click(SUBMIT_BUTTON);
    }

    public void clickContinue() {
        elements.click(CONTINUE_BUTTON);
    }
}
