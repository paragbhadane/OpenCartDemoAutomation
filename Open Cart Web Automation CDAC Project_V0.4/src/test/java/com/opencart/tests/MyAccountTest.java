package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;
import com.opencart.utils.RandomDataCreator;

/**
 * Module 12 (My Account): Account dashboard, Edit Account, Change Password,
 * Newsletter subscription, Order History/Info, and secondary account subpages.
 */
public class MyAccountTest extends BaseTest {

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive" })
    public void verifyAccountDashboardAndSubpageLinks(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);

        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));
        assertThat(pages.account.getMyAccountHeadingLocator())
                .hasText(PageRoute.ACCOUNT.getExpectedTitle());
        assertThat(pages.account.getEditAccountLinkLocator()).isVisible();
        assertThat(pages.account.getChangePasswordLinkLocator()).isVisible();
        assertThat(pages.account.getAddressBookLinkLocator()).isVisible();
        assertThat(pages.account.getOrderHistoryLinkLocator()).isVisible();
        assertThat(pages.account.getNewsletterLinkLocator()).isVisible();
    }

    @Test(groups = { "regression", "functional", "positive", "negative" })
    public void verifyEditAccountPositiveAndValidation() {
        String email = registerFreshUser("editacc", "InitialPass12!");
        pages.register.clickSuccessContinue();

        pages.account.clickEditAccount();
        assertThat(page).hasURL(Pattern.compile(PageRoute.EDIT_ACCOUNT.getRouteParam()));
        assertThat(pages.editAccount.getHeadingLocator())
                .hasText(PageRoute.EDIT_ACCOUNT.getExpectedTitle());

        // Negative validation with blank fields
        pages.editAccount.updateAccountInfo("", "", "");
        assertThat(pages.editAccount.getFirstNameErrorLocator())
                .hasText(AlertMessage.FIRSTNAME_ERROR.getText());
        assertThat(pages.editAccount.getLastNameErrorLocator())
                .hasText(AlertMessage.LASTNAME_ERROR.getText());
        assertThat(pages.editAccount.getEmailErrorLocator())
                .hasText(AlertMessage.EMAIL_ERROR.getText());

        // Positive update
        pages.editAccount.updateAccountInfo("UpdatedFirst", "UpdatedLast", email);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.ACCOUNT_UPDATED.getText());
    }

    @Test(groups = { "regression", "functional", "positive", "negative", "critical" })
    public void verifyChangePasswordAndRelogin() {
        String email = registerFreshUser("chgpwd", "OldPass123!");
        pages.register.clickSuccessContinue();

        pages.account.clickChangePassword();
        assertThat(page).hasURL(Pattern.compile(PageRoute.CHANGE_PASSWORD.getRouteParam()));
        assertThat(pages.changePassword.getHeadingLocator())
                .hasText(PageRoute.CHANGE_PASSWORD.getExpectedTitle());

        // Short password & confirmation mismatch
        pages.changePassword.changePassword("12", "mismatch");
        assertThat(pages.changePassword.getPasswordErrorLocator())
                .hasText(AlertMessage.PASSWORD_ERROR.getText());
        assertThat(pages.changePassword.getConfirmErrorLocator())
                .hasText(AlertMessage.PASSWORD_CONFIRM_MISMATCH.getText());

        // Valid password update
        String newPassword = "NewSecurePass99!";
        pages.changePassword.changePassword(newPassword, newPassword);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.PASSWORD_UPDATED.getText());

        // Logout & verify new password works
        pages.common.clickLogout();
        pages.common.clickLogin();
        pages.login.login(email, newPassword);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyNewsletterSubscriptionToggle() {
        registerFreshUser("news", "NewsPass123!");
        pages.register.clickSuccessContinue();

        pages.account.clickNewsletter();
        assertThat(page).hasURL(Pattern.compile(PageRoute.NEWSLETTER.getRouteParam()));
        assertThat(pages.newsletter.getHeadingLocator())
                .hasText(PageRoute.NEWSLETTER.getExpectedTitle());

        pages.newsletter.setSubscription(true);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.NEWSLETTER_UPDATED.getText());

        pages.account.clickNewsletter();
        Assert.assertTrue(pages.newsletter.isSubscribed());
        pages.newsletter.setSubscription(false);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.NEWSLETTER_UPDATED.getText());
    }

    @Test(groups = { "smoke", "regression", "functional", "positive" })
    public void verifyOrderHistoryAndOrderDetails() {
        registerFreshUser("ordhist", "OrderPass123!");

        // Place 1 local order with iPhone
        pages.common.searchProduct("iPhone");
        pages.searchResults.openProduct("iPhone");
        pages.productDetails.clickAddToCart();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();

        pages.common.clickShoppingCart();
        pages.cart.clickCheckout();
        pages.checkout.fillLoggedInShippingAddressAndSave(
                "Order", "Tester", "QA Lab", "221B Baker St", "", "London", "NW1 6XE", "222", "3553");
        pages.common.dismissAlertIfVisible();
        pages.checkout.selectFlatRateShippingMethod();
        pages.common.dismissAlertIfVisible();
        pages.checkout.selectCashOnDeliveryPaymentMethod();
        pages.checkout.clickConfirmOrder();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ORDER_SUCCESS.getRouteParam()));

        pages.common.clickMyAccount();
        pages.account.clickOrderHistory();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ORDER_HISTORY.getRouteParam()));
        Assert.assertEquals(pages.orderHistory.getOrderCount(), 1);
        Assert.assertEquals(pages.orderHistory.getFirstOrderStatus(), "Pending");

        pages.orderHistory.viewFirstOrder();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ORDER_INFO.getRouteParam()));
        assertThat(pages.orderHistory.getHeadingLocator()).containsText("Order #");
        assertThat(pages.orderHistory.getOrderInfoContentLocator()).containsText("Flat Shipping Rate");
        assertThat(pages.orderHistory.getOrderInfoContentLocator()).containsText("Cash On Delivery");
        assertThat(pages.orderHistory.getReorderButtonLocator()).isVisible();
        assertThat(pages.orderHistory.getReturnButtonLocator()).isVisible();
    }

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "positive" })
    public void verifySecondaryAccountSubpages(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        pages.account.clickDownloads();
        assertThat(page).hasURL(Pattern.compile(PageRoute.DOWNLOADS.getRouteParam()));
        assertThat(pages.account.getSubpageHeadingLocator())
                .hasText(PageRoute.DOWNLOADS.getExpectedTitle());
        assertThat(pages.account.getSubpageContentLocator())
                .containsText(AlertMessage.DOWNLOADS_EMPTY.getText());

        pages.common.clickMyAccount();
        pages.account.clickRewardPoints();
        assertThat(page).hasURL(Pattern.compile(PageRoute.REWARD_POINTS.getRouteParam()));
        assertThat(pages.account.getSubpageHeadingLocator())
                .hasText(PageRoute.REWARD_POINTS.getExpectedTitle());
        assertThat(pages.account.getSubpageContentLocator())
                .containsText(AlertMessage.REWARDS_EMPTY.getText());

        pages.common.clickMyAccount();
        pages.account.clickTransactions();
        assertThat(page).hasURL(Pattern.compile(PageRoute.TRANSACTIONS.getRouteParam()));
        assertThat(pages.account.getSubpageHeadingLocator())
                .hasText(PageRoute.TRANSACTIONS.getExpectedTitle());
        assertThat(pages.account.getSubpageContentLocator())
                .containsText(AlertMessage.TRANSACTIONS_EMPTY.getText());

        pages.common.clickMyAccount();
        pages.account.clickReturns();
        assertThat(page).hasURL(Pattern.compile(PageRoute.RETURNS.getRouteParam()));
        assertThat(pages.account.getSubpageHeadingLocator())
                .hasText(PageRoute.RETURNS.getExpectedTitle());
        assertThat(pages.account.getSubpageContentLocator())
                .containsText(AlertMessage.RETURNS_EMPTY.getText());
    }

    private String registerFreshUser(String prefix, String password) {
        String email = RandomDataCreator.getUniqueEmail(prefix);
        pages.common.clickRegister();
        pages.register.registerUser(
                RandomDataCreator.getRandomFirstName(),
                RandomDataCreator.getRandomLastName(),
                email,
                password,
                false,
                true);
        assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
        return email;
    }
}
