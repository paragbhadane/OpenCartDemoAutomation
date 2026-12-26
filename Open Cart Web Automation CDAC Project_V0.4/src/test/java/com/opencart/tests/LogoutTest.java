package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.config.ConfigReader;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AccountMenuOption;
import com.opencart.enums.PageRoute;

/**
 * Module 3 (Logout & Session): Logout workflow, protected route redirection, and OC4 token enforcement.
 */
public class LogoutTest extends BaseTest {

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "critical" })
    public void verifySuccessfulLogoutAndContinueHome(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        pages.common.clickLogout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGOUT.getRouteParam()));
        assertThat(pages.account.getLogoutHeadingLocator())
                .hasText(PageRoute.LOGOUT.getExpectedTitle());

        pages.account.clickLogoutContinue();
        assertThat(page).hasTitle(PageRoute.HOME.getExpectedTitle());
        Assert.assertTrue(pages.common.isAccountOptionVisible(AccountMenuOption.LOGIN),
                "Login option should be displayed after logging out");
    }

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "negative", "critical" })
    public void verifyProtectedPagesRedirectAfterLogout(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        pages.common.clickLogout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGOUT.getRouteParam()));

        String baseUrl = getBaseUrl();
        String[] protectedRoutes = {
            PageRoute.ACCOUNT.getRouteParam(),
            PageRoute.EDIT_ACCOUNT.getRouteParam(),
            PageRoute.ADDRESS_BOOK.getRouteParam(),
            PageRoute.ORDER_HISTORY.getRouteParam()
        };

        for (String route : protectedRoutes) {
            page.navigate(baseUrl + "index.php?" + route);
            assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
            assertThat(page).hasTitle(PageRoute.LOGIN.getExpectedTitle());
        }
    }

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "negative" })
    public void verifySessionRequiresCustomerToken(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile("customer_token="));

        // Navigating to account/account without customer_token redirects to Login in OC4
        page.navigate(getBaseUrl() + "index.php?" + PageRoute.ACCOUNT.getRouteParam());
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
    }

    private String getBaseUrl() {
        String url = ConfigReader.getProperty("url");
        return url.endsWith("/") ? url : url + "/";
    }
}
