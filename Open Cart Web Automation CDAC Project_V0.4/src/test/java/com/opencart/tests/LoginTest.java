package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AccountMenuOption;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;
import com.opencart.utils.RandomDataCreator;

/**
 * Module 3 (Login): Valid login, invalid login matrix, password masking, and safe lockout check.
 */
public class LoginTest extends BaseTest {

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "critical", "crossbrowser" })
    public void verifyValidLogin(String email, String password) {
        pages.common.clickLogin();
        assertThat(pages.login.getReturningCustomerHeadingLocator()).isVisible();

        pages.login.login(email, password);

        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));
        assertThat(page).hasURL(Pattern.compile("customer_token="));
        assertThat(pages.account.getMyAccountHeadingLocator())
                .hasText(PageRoute.ACCOUNT.getExpectedTitle());
        Assert.assertTrue(pages.common.isAccountOptionVisible(AccountMenuOption.LOGOUT));
    }

    @Test(dataProvider = "invalidLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "sanity", "regression", "functional", "negative", "critical" })
    public void verifyInvalidLoginScenarios(Map<String, String> row) {
        pages.common.clickLogin();
        pages.login.login(row.get("email"), row.get("password"));

        assertThat(pages.common.getDangerAlertLocator())
                .containsText(row.get("expectedError"));
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
    }

    @Test(groups = { "sanity", "regression", "functional", "positive" })
    public void verifyPasswordFieldIsMasked() {
        pages.common.clickLogin();
        Assert.assertEquals(pages.login.getPasswordInputType(), "password",
                "Password field must use type='password' for masking");
    }

    @Test(groups = { "regression", "functional", "negative" })
    public void verifyRepeatedInvalidLoginSafetyCheck() {
        // Register a disposable account so repeated wrong-password attempts never affect validUser
        String disposableEmail = RandomDataCreator.getUniqueEmail("lockchk");
        pages.common.clickRegister();
        pages.register.registerUser("Lock", "Test", disposableEmail, "InitPass123!", false, true);
        assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
        pages.common.clickLogout();

        pages.common.clickLogin();
        for (int attempt = 1; attempt <= 6; attempt++) {
            pages.login.login(disposableEmail, "WrongPass_" + attempt);
            assertThat(pages.common.getDangerAlertLocator())
                    .containsText(AlertMessage.INVALID_LOGIN.getText());
            pages.common.dismissAlertIfVisible();
        }
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
    }
}
