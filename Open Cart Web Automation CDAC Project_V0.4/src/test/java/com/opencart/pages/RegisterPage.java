package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart 4.x User Registration and Registration Success pages.
 */
public class RegisterPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator FIRST_NAME_INPUT;
    private final Locator LAST_NAME_INPUT;
    private final Locator EMAIL_INPUT;
    private final Locator PASSWORD_INPUT;
    private final Locator NEWSLETTER_SWITCH;
    private final Locator PRIVACY_POLICY_SWITCH;
    private final Locator CONTINUE_BUTTON;
    private final Locator SUCCESS_CONTINUE_BUTTON;

    private final Locator FIRST_NAME_ERROR;
    private final Locator LAST_NAME_ERROR;
    private final Locator EMAIL_ERROR;
    private final Locator PASSWORD_ERROR;

    public RegisterPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        FIRST_NAME_INPUT = page.locator("#input-firstname");
        LAST_NAME_INPUT = page.locator("#input-lastname");
        EMAIL_INPUT = page.locator("#input-email");
        PASSWORD_INPUT = page.locator("#input-password");
        NEWSLETTER_SWITCH = page.locator("#input-newsletter");
        PRIVACY_POLICY_SWITCH = page.locator("input[type='checkbox'][name='agree']");
        CONTINUE_BUTTON = page.locator("#form-register button[type='submit']");
        SUCCESS_CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");

        FIRST_NAME_ERROR = page.locator("#error-firstname");
        LAST_NAME_ERROR = page.locator("#error-lastname");
        EMAIL_ERROR = page.locator("#error-email");
        PASSWORD_ERROR = page.locator("#error-password");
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

    public Locator getPasswordErrorLocator() {
        return PASSWORD_ERROR;
    }

    public void enterFirstName(String firstName) {
        Log.info("Entering First Name: " + firstName);
        elements.enterText(FIRST_NAME_INPUT, firstName);
    }

    public void enterLastName(String lastName) {
        Log.info("Entering Last Name: " + lastName);
        elements.enterText(LAST_NAME_INPUT, lastName);
    }

    public void enterEmail(String email) {
        Log.info("Entering E-Mail: " + email);
        elements.enterText(EMAIL_INPUT, email);
    }

    public void enterPassword(String password) {
        Log.info("Entering Password");
        elements.enterText(PASSWORD_INPUT, password);
    }

    public void setNewsletterSubscription(boolean subscribe) {
        Log.info("Setting Newsletter subscription to: " + subscribe);
        if (subscribe) {
            elements.check(NEWSLETTER_SWITCH);
        } else {
            elements.uncheck(NEWSLETTER_SWITCH);
        }
    }

    public void setPrivacyPolicyAgreement(boolean agree) {
        Log.info("Setting Privacy Policy agreement to: " + agree);
        if (agree) {
            elements.check(PRIVACY_POLICY_SWITCH);
        } else {
            elements.uncheck(PRIVACY_POLICY_SWITCH);
        }
    }

    public void clickContinue() {
        Log.info("Submitting registration form");
        elements.click(CONTINUE_BUTTON);
    }

    public void registerUser(
            String firstName,
            String lastName,
            String email,
            String password,
            boolean newsletter,
            boolean agreePrivacy) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        setNewsletterSubscription(newsletter);
        setPrivacyPolicyAgreement(agreePrivacy);
        clickContinue();
    }

    public void clickSuccessContinue() {
        Log.info("Clicking Continue on registration success page");
        elements.click(SUCCESS_CONTINUE_BUTTON);
    }

    public boolean isEmailHtml5Invalid() {
        return Boolean.TRUE.equals(EMAIL_INPUT.evaluate("el => !el.checkValidity()"));
    }
}
