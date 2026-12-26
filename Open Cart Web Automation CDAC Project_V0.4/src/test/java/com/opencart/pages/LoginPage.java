package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for the OpenCart 4.x Account Login Page.
 */
public class LoginPage extends BasePage {

    private final Locator RETURNING_CUSTOMER_HEADING;
    private final Locator EMAIL_INPUT;
    private final Locator PASSWORD_INPUT;
    private final Locator LOGIN_BUTTON;
    private final Locator FORGOTTEN_PASSWORD_LINK;
    private final Locator NEW_CUSTOMER_CONTINUE_BUTTON;

    public LoginPage(Page page) {
        super(page);
        RETURNING_CUSTOMER_HEADING = page.locator("#content h2").filter(
                new Locator.FilterOptions().setHasText("Returning Customer"));
        EMAIL_INPUT = page.locator("#input-email");
        PASSWORD_INPUT = page.locator("#input-password");
        LOGIN_BUTTON = page.locator("#form-login button[type='submit']");
        FORGOTTEN_PASSWORD_LINK = page.locator("#form-login a[href*='route=account/forgotten']");
        NEW_CUSTOMER_CONTINUE_BUTTON = page.locator("#content a[href*='route=account/register'].btn.btn-primary");
    }

    public Locator getReturningCustomerHeadingLocator() {
        return RETURNING_CUSTOMER_HEADING;
    }

    public void enterEmail(String email) {
        Log.info("Entering login email: " + email);
        elements.enterText(EMAIL_INPUT, email);
    }

    public void enterPassword(String password) {
        Log.info("Entering login password");
        elements.enterText(PASSWORD_INPUT, password);
    }

    public void clickLogin() {
        Log.info("Clicking Login button");
        elements.click(LOGIN_BUTTON);
    }

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public void clickForgottenPassword() {
        Log.info("Clicking Forgotten Password link");
        elements.click(FORGOTTEN_PASSWORD_LINK);
    }

    public void clickNewCustomerContinue() {
        Log.info("Clicking New Customer Continue button");
        elements.click(NEW_CUSTOMER_CONTINUE_BUTTON);
    }

    public String getPasswordInputType() {
        return elements.getAttribute(PASSWORD_INPUT, "type");
    }
}
