package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.enums.AccountMenuOption;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.CategoryName;
import com.opencart.enums.PageRoute;
import com.opencart.models.ProductItem;
import com.opencart.utils.RandomDataCreator;

/**
 * Module 14: End-to-End business workflow tests covering all 7 customer journeys.
 */
public class EndToEndTest extends BaseTest {

    @Test(groups = { "e2e", "regression", "functional", "positive", "critical" })
    public void verifyE2ERegisterBrowseCartCheckoutLogout() {
        String email = registerFreshUser("e2e1", "E2ePass123!");

        // Browse Tablets category and add Samsung Galaxy Tab 10.1 / available product or iPhone
        pages.common.navigateToCategory(CategoryName.PHONES_AND_PDAS);
        pages.category.openProduct("iPhone");
        String unitPrice = pages.productDetails.getUnitPrice();
        pages.productDetails.clickAddToCart();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();
        pages.context.addOrUpdateCartItem("iPhone", 1, unitPrice);

        completeLoggedInCheckout("Alice", "Walker", "10 Downing Street", "London", "SW1A 2AA");

        pages.common.clickLogout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGOUT.getRouteParam()));
        Assert.assertTrue(pages.common.isAccountOptionVisible(AccountMenuOption.LOGIN));
        Assert.assertNotNull(email);
    }

    @Test(groups = { "e2e", "regression", "functional", "positive", "critical" })
    public void verifyE2ELoginSearchPdpUpdateCartCheckout() {
        String email = registerFreshUser("e2e2", "E2ePass123!");
        pages.common.clickLogout();

        pages.common.clickLogin();
        pages.login.login(email, "E2ePass123!");
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        addProductViaSearchAndTrack("iPhone", 1);

        pages.common.clickShoppingCart();
        pages.cart.updateQuantity("iPhone", 2);
        pages.context.updateCartItemQuantity("iPhone", 2);

        completeLoggedInCheckout("Bob", "Miller", "221B Baker St", "London", "NW1 6XE");
    }

    @Test(groups = { "e2e", "regression", "functional", "positive", "critical" })
    public void verifyE2ELoginWishlistToCartCheckout() {
        registerFreshUser("e2e3", "E2ePass123!");

        pages.common.searchProduct("iPhone");
        pages.searchResults.openProduct("iPhone");
        String unitPrice = pages.productDetails.getUnitPrice();
        pages.productDetails.clickAddToWishlist();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.WISHLIST_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();
        pages.context.addWishlistItem("iPhone", unitPrice);

        pages.common.clickWishlist();
        Assert.assertEquals(pages.wishlist.getWishlistItemsAsMapList(), pages.context.getWishlistMapList());

        pages.wishlist.addToCartFromWishlist("iPhone");
        pages.context.addOrUpdateCartItem("iPhone", 1, unitPrice);
        pages.common.dismissAlertIfVisible();

        completeLoggedInCheckout("Clara", "Oswald", "14 Fleet Street", "London", "EC4Y 1AA");
    }

    @Test(groups = { "e2e", "regression", "functional", "positive" })
    public void verifyE2ECategoryCompareAddToCart() {
        pages.common.navigateToCategory(CategoryName.DESKTOPS);
        pages.category.openProduct("MacBook");
        String unitPrice = pages.productDetails.getUnitPrice();
        pages.productDetails.clickCompareThisProduct();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.COMPARE_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();

        pages.common.navigateToCategory(CategoryName.PHONES_AND_PDAS);
        pages.category.openProduct("iPhone");
        pages.productDetails.clickCompareThisProduct();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.COMPARE_ADDED_PREFIX.getText());

        pages.common.clickLinkInsideAlert("product comparison");
        pages.compare.addToCart("MacBook");
        pages.context.addOrUpdateCartItem("MacBook", 1, unitPrice);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());

        pages.common.clickShoppingCart();
        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());
    }

    @Test(groups = { "e2e", "regression", "functional", "positive", "critical" })
    public void verifyE2EGuestSearchCartCheckout() {
        addProductViaSearchAndTrack("iPhone", 1);

        pages.common.clickShoppingCart();
        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());
        pages.cart.getCartItems().forEach(
                item -> pages.context.syncCartItemTotal(item.getProductName(), item.getTotalPrice()));

        pages.cart.clickCheckout();
        pages.checkout.fillGuestDetailsAndSave(
                "Guest",
                "Buyer",
                RandomDataCreator.getUniqueEmail("e2eguest"),
                "Guest Co",
                "50 Abbey Road",
                "",
                "London",
                "NW8 9AY",
                "222",
                "3553");
        pages.common.dismissAlertIfVisible();
        pages.checkout.selectFlatRateShippingMethod();
        pages.common.dismissAlertIfVisible();
        pages.checkout.selectCashOnDeliveryPaymentMethod();

        Assert.assertEquals(
                pages.checkout.getOrderSummaryItemsAsMapList(),
                pages.context.getCartCheckoutMapList());
        pages.checkout.clickConfirmOrder();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ORDER_SUCCESS.getRouteParam()));
        assertThat(pages.checkout.getHeadingLocator())
                .hasText(PageRoute.ORDER_SUCCESS.getExpectedTitle());
    }

    @Test(groups = { "e2e", "regression", "functional", "positive" })
    public void verifyE2ELoginUpdateAccountVerifyLogout() {
        String email = registerFreshUser("e2e6", "E2ePass123!");
        pages.register.clickSuccessContinue();

        pages.account.clickEditAccount();
        pages.editAccount.updateAccountInfo("VerifiedFirst", "VerifiedLast", email);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.ACCOUNT_UPDATED.getText());

        pages.common.clickLogout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGOUT.getRouteParam()));
        pages.common.clickLogin();
        pages.login.login(email, "E2ePass123!");
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));
        pages.account.clickEditAccount();

        Assert.assertEquals(pages.editAccount.getFirstNameValue(), "VerifiedFirst");
        Assert.assertEquals(pages.editAccount.getLastNameValue(), "VerifiedLast");

        pages.common.clickLogout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGOUT.getRouteParam()));
    }

    @Test(groups = { "e2e", "regression", "functional", "positive" })
    public void verifyE2EMultiProductCartTotalsAndClear() {
        addProductViaSearchAndTrack("MacBook", 1);
        addProductViaSearchAndTrack("iPhone", 1);

        pages.common.clickShoppingCart();
        assertProductMapListsMatch(
                pages.cart.getCartItemsAsBasicMapList(),
                pages.context.getCartBasicMapList(),
                "Cart items must match stored Cart Map List");

        BigDecimal cartTotal = ProductItem.parsePrice(pages.cart.getTotalValueByLabel("Total"));
        Assert.assertEquals(cartTotal, pages.context.getExpectedCartSubTotal(),
                "Cart Total for qty=1 MacBook + qty=1 iPhone must match expected sum");

        pages.cart.removeProduct("MacBook");
        pages.context.removeCartItem("MacBook");
        pages.cart.removeProduct("iPhone");
        pages.context.removeCartItem("iPhone");

        assertThat(pages.cart.getEmptyCartMessageLocator())
                .hasText(AlertMessage.EMPTY_CART.getText());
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

    private void addProductViaSearchAndTrack(String productName, int quantity) {
        pages.common.searchProduct(productName);
        pages.searchResults.openProduct(productName);
        String unitPrice = pages.productDetails.getUnitPrice();
        pages.productDetails.addToCartWithQuantity(quantity);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();
        pages.context.addOrUpdateCartItem(productName, quantity, unitPrice);
    }

    private void completeLoggedInCheckout(
            String firstName,
            String lastName,
            String address1,
            String city,
            String postcode) {
        pages.common.clickShoppingCart();
        assertProductMapListsMatch(
                pages.cart.getCartItemsAsBasicMapList(),
                pages.context.getCartBasicMapList(),
                "Cart items must match Cart Map List");
        pages.cart.getCartItems().forEach(
                item -> pages.context.syncCartItemTotal(item.getProductName(), item.getTotalPrice()));

        pages.cart.clickCheckout();
        pages.checkout.fillLoggedInShippingAddressAndSave(
                firstName, lastName, "QA Corp", address1, "", city, postcode, "222", "3553");
        pages.common.dismissAlertIfVisible();
        pages.checkout.selectFlatRateShippingMethod();
        pages.common.dismissAlertIfVisible();
        pages.checkout.selectCashOnDeliveryPaymentMethod();

        assertProductMapListsMatch(
                pages.checkout.getOrderSummaryItemsAsMapList(),
                pages.context.getCartCheckoutMapList(),
                "Checkout order summary must match stored Cart Map list");

        pages.checkout.clickConfirmOrder();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ORDER_SUCCESS.getRouteParam()));
        assertThat(pages.checkout.getHeadingLocator())
                .hasText(PageRoute.ORDER_SUCCESS.getExpectedTitle());
    }
}
