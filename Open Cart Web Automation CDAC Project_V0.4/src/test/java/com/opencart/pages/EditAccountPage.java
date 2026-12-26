package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart My Account Information (route=account/edit).
 */
public class EditAccountPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator FIRST_NAME_INPUT;
    private final Locator LAST_NAME_INPUT;
    private final Locator EMAIL_INPUT;
    private final Locator CONTINUE_BUTTON;
    private final Locator BACK_BUTTON;

    private final Locator FIRST_NAME_ERROR;
    private final Locator LAST_NAME_ERROR;
    private final Locator EMAIL_ERROR;

    public EditAccountPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        FIRST_NAME_INPUT = page.locator("#input-firstname");
        LAST_NAME_INPUT = page.locator("#input-lastname");
        EMAIL_INPUT = page.locator("#input-email");
        CONTINUE_BUTTON = page.locator("#form-account button[type='submit'], #content form button[type='submit']").first();
        BACK_BUTTON = page.locator("#content a.btn.btn-light");
        FIRST_NAME_ERROR = page.locator("#error-firstname");
        LAST_NAME_ERROR = page.locator("#error-lastname");
        EMAIL_ERROR = page.locator("#error-email");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getFirstNameErrorLocator() {
        return FIRST_NAME_ERROR;
    }

    public Locator getLastNameErrorLocator() {
        return LAST_NAME_ERROR;
    }

    public Locator getEmailErrorLocator() {
        return EMAIL_ERROR;
    }

    public String getFirstNameValue() {
        return elements.getValue(FIRST_NAME_INPUT).trim();
    }

    public String getLastNameValue() {
        return elements.getValue(LAST_NAME_INPUT).trim();
    }

    public String getEmailValue() {
        return elements.getValue(EMAIL_INPUT).trim();
    }

    public void updateAccountInfo(String firstName, String lastName, String email) {
        Log.info("Updating account info: " + firstName + " " + lastName);
        elements.enterText(FIRST_NAME_INPUT, firstName);
        elements.enterText(LAST_NAME_INPUT, lastName);
        elements.enterText(EMAIL_INPUT, email);
        elements.click(CONTINUE_BUTTON);
    }

    public void clickBack() {
        elements.click(BACK_BUTTON);
    }
}
