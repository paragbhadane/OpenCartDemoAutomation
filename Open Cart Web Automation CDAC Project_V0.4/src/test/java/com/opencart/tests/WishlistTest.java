package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;

/**
 * Module 9: Wishlist tests covering guest prompt/redirect, multiple & duplicate items,
 * Wishlist Map List verification, persistence across relogin, move to cart, and empty state.
 */
public class WishlistTest extends BaseTest {

    @Test(groups = { "smoke", "regression", "functional", "negative", "critical" })
    public void verifyGuestWishlistPromptAndLoginRedirect() {
        pages.home.addFeaturedProductToWishlist("MacBook");
        assertThat(pages.common.getAlertLocator())
                .containsText(AlertMessage.WISHLIST_LOGIN_REQUIRED.getText());

        pages.common.clickWishlist();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));
    }

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "critical" })
    public void verifyWishlistMultipleAndDuplicateHandling(String email, String password) {
        loginAndClearWishlistAndCart(email, password);

        // Add MacBook twice (duplicate) and iPhone once
        addProductToWishlistAndTrack("MacBook");
        addProductToWishlistAndTrack("MacBook");
        addProductToWishlistAndTrack("iPhone");

        pages.common.clickWishlist();
        assertThat(page).hasURL(Pattern.compile(PageRoute.WISHLIST.getRouteParam()));
        Assert.assertEquals(pages.wishlist.getRowCount(), 2,
                "Duplicate wishlist add should not create a duplicate row");
        assertProductMapListsMatch(
                pages.wishlist.getWishlistItemsAsMapList(),
                pages.context.getWishlistMapList(),
                "Wishlist table must match stored Wishlist Map list");

        pages.wishlist.removeFromWishlist("MacBook");
        pages.wishlist.removeFromWishlist("iPhone");
        assertThat(pages.wishlist.getEmptyWishlistMessageLocator())
                .hasText(AlertMessage.EMPTY_WISHLIST.getText());
    }

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "positive" })
    public void verifyWishlistPersistenceMoveToCartAndEmptyState(String email, String password) {
        loginAndClearWishlistAndCart(email, password);

        addProductToWishlistAndTrack("MacBook");

        // Logout and relogin to verify wishlist persists in user account
        pages.common.clickLogout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGOUT.getRouteParam()));
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        pages.common.clickWishlist();
        assertThat(page).hasURL(Pattern.compile(PageRoute.WISHLIST.getRouteParam()));
        assertProductMapListsMatch(
                pages.wishlist.getWishlistItemsAsMapList(),
                pages.context.getWishlistMapList(),
                "Wishlist item must persist after logout and relogin");

        // Move to cart & verify Cart Map parity
        String unitPrice = pages.context.getWishlistMap().get("MacBook").getFormattedUnitPrice();
        pages.wishlist.addToCartFromWishlist("MacBook");
        pages.context.addOrUpdateCartItem("MacBook", 1, unitPrice);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();

        pages.wishlist.removeFromWishlist("MacBook");
        pages.context.removeWishlistItem("MacBook");
        assertThat(pages.wishlist.getEmptyWishlistMessageLocator())
                .hasText(AlertMessage.EMPTY_WISHLIST.getText());

        pages.common.clickShoppingCart();
        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());

        // Cleanup shared validUser cart
        pages.cart.removeProduct("MacBook");
    }

    private void loginAndClearWishlistAndCart(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        pages.common.clickWishlist();
        while (true) {
            var items = pages.wishlist.getWishlistItems();
            if (items.isEmpty()) {
                break;
            }
            pages.wishlist.removeFromWishlist(items.get(0).getProductName());
        }
        pages.common.clickShoppingCart();
        while (true) {
            var cartItems = pages.cart.getCartItems();
            if (cartItems.isEmpty()) {
                break;
            }
            pages.cart.removeProduct(cartItems.get(0).getProductName());
        }
    }

    private void addProductToWishlistAndTrack(String productName) {
        pages.common.searchProduct(productName);
        pages.searchResults.openProduct(productName);
        String unitPrice = pages.productDetails.getUnitPrice();
        pages.productDetails.clickAddToWishlist();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.WISHLIST_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();
        pages.context.addWishlistItem(productName, unitPrice);
    }
}
