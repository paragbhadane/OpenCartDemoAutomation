package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;
import com.opencart.utils.RandomDataCreator;

/**
 * Module 4: Forgotten Password navigation, valid disposable-user reset, and invalid/empty validations.
 */
public class ForgotPasswordTest extends BaseTest {

    @Test(groups = { "smoke", "regression", "functional", "positive" })
    public void verifyNavigationAndBackButton() {
        pages.common.clickLogin();
        pages.login.clickForgottenPassword();

        assertThat(page).hasURL(Pattern.compile(PageRoute.FORGOT_PASSWORD.getRouteParam()));
        assertThat(pages.forgotPassword.getHeadingLocator())
                .hasText(PageRoute.FORGOT_PASSWORD.getExpectedTitle());

        pages.forgotPassword.clickBack();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyValidRegisteredEmailReset() {
        // Use a newly registered disposable user so shared validUser credentials remain intact
        String disposableEmail = RandomDataCreator.getUniqueEmail("pwdreset");
        pages.common.clickRegister();
        pages.register.registerUser("Pwd", "Reset", disposableEmail, "ResetPass123!", false, true);
        assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
        pages.common.clickLogout();

        pages.common.clickLogin();
        pages.login.clickForgottenPassword();
        pages.forgotPassword.submitEmail(disposableEmail);

        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.FORGOT_PASSWORD_SUCCESS.getText());
    }

    @Test(dataProvider = "forgotPasswordData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "negative" })
    public void verifyInvalidForgotPasswordInputs(Map<String, String> row) {
        pages.common.clickLogin();
        pages.login.clickForgottenPassword();
        pages.forgotPassword.submitEmail(row.get("email"));

        assertThat(page).hasURL(Pattern.compile(PageRoute.FORGOT_PASSWORD.getRouteParam()));
        assertThat(pages.common.getDangerAlertLocator())
                .containsText(row.get("expectedError"));
    }
}
