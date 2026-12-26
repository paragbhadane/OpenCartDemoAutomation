package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart 4.x Forgotten Password Page (route=account/forgotten).
 */
public class ForgotPasswordPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator EMAIL_INPUT;
    private final Locator CONTINUE_BUTTON;
    private final Locator BACK_BUTTON;

    public ForgotPasswordPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        EMAIL_INPUT = page.locator("#input-email");
        CONTINUE_BUTTON = page.locator("#form-forgotten button[type='submit']");
        BACK_BUTTON = page.locator("#form-forgotten a.btn.btn-light");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public void submitEmail(String email) {
        Log.info("Submitting email on Forgotten Password page: " + email);
        elements.enterText(EMAIL_INPUT, email);
        elements.click(CONTINUE_BUTTON);
    }

    public void clickBack() {
        Log.info("Clicking Back on Forgotten Password page");
        elements.click(BACK_BUTTON);
    }
}
