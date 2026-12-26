package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Change Password Page (route=account/password).
 */
public class ChangePasswordPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator PASSWORD_INPUT;
    private final Locator CONFIRM_INPUT;
    private final Locator CONTINUE_BUTTON;
    private final Locator BACK_BUTTON;
    private final Locator PASSWORD_ERROR;
    private final Locator CONFIRM_ERROR;

    public ChangePasswordPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        PASSWORD_INPUT = page.locator("#input-password");
        CONFIRM_INPUT = page.locator("#input-confirm");
        CONTINUE_BUTTON = page.locator("#content form button[type='submit']").first();
        BACK_BUTTON = page.locator("#content a.btn.btn-light");
        PASSWORD_ERROR = page.locator("#error-password");
        CONFIRM_ERROR = page.locator("#error-confirm");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getPasswordErrorLocator() {
        return PASSWORD_ERROR;
    }

    public Locator getConfirmErrorLocator() {
        return CONFIRM_ERROR;
    }

    public void changePassword(String newPassword, String confirmPassword) {
        Log.info("Submitting password change form");
        elements.enterText(PASSWORD_INPUT, newPassword);
        elements.enterText(CONFIRM_INPUT, confirmPassword);
        elements.click(CONTINUE_BUTTON);
    }

    public void clickBack() {
        elements.click(BACK_BUTTON);
    }
}
