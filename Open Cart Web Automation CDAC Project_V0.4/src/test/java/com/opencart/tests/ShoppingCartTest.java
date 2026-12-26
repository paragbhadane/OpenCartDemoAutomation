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
 * Module 8: Shopping Cart tests covering single/multiple/duplicate items, Map parity,
 * quantity updates, removal, invalid/out-of-stock quantities, mini-cart, persistence, and coupons/vouchers.
 */
public class ShoppingCartTest extends BaseTest {

    @Test(groups = { "smoke", "sanity", "regression", "functional", "positive", "critical", "crossbrowser" })
    public void verifySingleAndMultipleProductsWithMapParity() {
        addProductAndTrack("MacBook", 1);
        addProductAndTrack("iPhone", 2);

        pages.common.clickShoppingCart();
        assertThat(page).hasURL(Pattern.compile(PageRoute.CART.getRouteParam()));
        Assert.assertEquals(pages.cart.getRowCount(), 2);
        assertProductMapListsMatch(
                pages.cart.getCartItemsAsBasicMapList(),
                pages.context.getCartBasicMapList(),
                "Cart rows must match stored TestContext Cart Map List");
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyAddingSameProductIncrementsQuantity() {
        addProductAndTrack("MacBook", 1);
        addProductAndTrack("MacBook", 1);

        pages.common.clickShoppingCart();
        Assert.assertEquals(pages.cart.getRowCount(), 1,
                "Adding the same product twice should merge into 1 cart row");
        Assert.assertEquals(
                pages.cart.getCartItemsAsBasicMapList(),
                pages.context.getCartBasicMapList());
    }

    @Test(dataProvider = "productCartData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "regression", "functional", "positive", "critical" })
    public void verifyUpdateQuantityAndTotalsCalculation(Map<String, String> row) {
        String productName = row.get("productName");
        int initialQty = Integer.parseInt(row.get("initialQty"));
        int updatedQty = Integer.parseInt(row.get("updatedQty"));

        addProductAndTrack(productName, initialQty);

        pages.common.clickShoppingCart();
        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());

        pages.cart.updateQuantity(productName, updatedQty);
        pages.context.updateCartItemQuantity(productName, updatedQty);

        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());
        Assert.assertFalse(pages.cart.getTotalValueByLabel("Sub-Total").isEmpty());
        Assert.assertFalse(pages.cart.getTotalValueByLabel("Total").isEmpty());
    }

    @Test(groups = { "smoke", "regression", "functional", "positive" })
    public void verifyRemoveIndividualAndAllProducts() {
        addProductAndTrack("MacBook", 1);
        addProductAndTrack("iPhone", 1);

        pages.common.clickShoppingCart();
        pages.cart.removeProduct("iPhone");
        pages.context.removeCartItem("iPhone");
        Assert.assertEquals(pages.cart.getRowCount(), 1);
        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());

        pages.cart.removeProduct("MacBook");
        pages.context.removeCartItem("MacBook");
        assertThat(pages.cart.getEmptyCartMessageLocator())
                .hasText(AlertMessage.EMPTY_CART.getText());
    }

    @Test(groups = { "regression", "functional", "negative", "boundary" })
    public void verifyInvalidQuantityUpdateRemovesItem() {
        String[] invalidValues = { "0", "-1", "abc" };
        for (String invalidQty : invalidValues) {
            pages.common.clickLogo();
            addProductAndTrack("MacBook", 1);
            pages.common.clickShoppingCart();

            pages.cart.updateQuantityRaw("MacBook", invalidQty);
            pages.context.removeCartItem("MacBook");
            assertThat(pages.common.getSuccessAlertLocator())
                    .containsText(AlertMessage.CART_MODIFIED.getText());
            Assert.assertEquals(pages.cart.getRowCount(), 0);
            assertThat(pages.common.getHeaderCartButtonLocator()).containsText("0 item(s) - $0.00");
            page.reload();
            assertThat(pages.cart.getEmptyCartMessageLocator())
                    .hasText(AlertMessage.EMPTY_CART.getText());
        }
    }

    @Test(groups = { "regression", "functional", "boundary", "negative" })
    public void verifyOutOfStockQuantityWarning() {
        addProductAndTrack("MacBook", 99999);
        pages.common.clickShoppingCart();

        Assert.assertTrue(pages.cart.hasStockWarningMarker("MacBook"),
                "Cart row should show '***' out-of-stock marker");
        assertThat(pages.cart.getPageDangerAlertLocator())
                .containsText(AlertMessage.STOCK_UNAVAILABLE.getText());
    }

    @Test(groups = { "smoke", "regression", "functional", "positive" })
    public void verifyMiniCartDropdownAndRemove() {
        addProductAndTrack("MacBook", 1);
        pages.common.openMiniCart();

        assertThat(pages.common.getMiniCartDropdownLocator()).isVisible();
        Assert.assertEquals(pages.common.getMiniCartItemCount(), 1);

        pages.common.removeItemFromMiniCart("MacBook");
        assertThat(pages.common.getHeaderCartButtonLocator()).containsText("0 item(s) - $0.00");
    }

    @Test(dataProvider = "validLoginData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "positive" })
    public void verifyCartNavigationAndPersistence(String email, String password) {
        pages.common.clickLogin();
        pages.login.login(email, password);
        assertThat(page).hasURL(Pattern.compile(PageRoute.ACCOUNT.getRouteParam()));

        // Ensure clean baseline cart
        pages.common.clickShoppingCart();
        while (!pages.cart.getCartItems().isEmpty()) {
            pages.cart.removeProduct(pages.cart.getCartItems().get(0).getProductName());
        }

        addProductAndTrack("MacBook", 1);
        pages.common.clickShoppingCart();
        pages.cart.clickContinueShopping();
        assertThat(page).hasTitle(PageRoute.HOME.getExpectedTitle());

        page.reload();
        pages.common.clickShoppingCart();
        Assert.assertEquals(pages.cart.getCartItemsAsBasicMapList(), pages.context.getCartBasicMapList());

        pages.cart.clickCheckout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.CHECKOUT.getRouteParam()));

        // Clean up persistent cart item on shared validUser
        pages.common.clickShoppingCart();
        pages.cart.removeProduct("MacBook");
    }

    @Test(dataProvider = "cartCouponData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "negative" })
    public void verifyInvalidCouponAndVoucherCodes(Map<String, String> row) {
        addProductAndTrack("MacBook", 1);
        pages.common.clickShoppingCart();

        if ("COUPON".equalsIgnoreCase(row.get("type"))) {
            pages.cart.applyCoupon(row.get("code"));
        } else {
            pages.cart.applyGiftVoucher(row.get("code"));
        }

        if ("DANGER".equalsIgnoreCase(row.get("expectedResult"))) {
            assertThat(pages.common.getDangerAlertLocator())
                    .containsText(row.get("expectedMessage"));
        } else {
            assertThat(pages.common.getSuccessAlertLocator())
                    .containsText(row.get("expectedMessage"));
        }
    }

    private void addProductAndTrack(String productName, int quantity) {
        pages.common.searchProduct(productName);
        pages.searchResults.openProduct(productName);
        String unitPrice = pages.productDetails.getUnitPrice();
        pages.productDetails.addToCartWithQuantity(quantity);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());
        pages.common.dismissAlertIfVisible();
        pages.context.addOrUpdateCartItem(productName, quantity, unitPrice);
    }
}
