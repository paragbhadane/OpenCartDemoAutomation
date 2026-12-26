package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.config.ConfigReader;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;
import com.opencart.utils.RandomDataCreator;

/**
 * Module 11: Checkout tests covering Guest and Logged-In checkout with Cart Map List parity,
 * address/postcode validation, empty-cart checkout redirect, and Terms availability check.
 */
public class CheckoutTest extends BaseTest {

    @Test(dataProvider = "checkoutData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "critical", "crossbrowser" })
    public void verifyCheckoutFlowsWithCartMapParity(Map<String, String> row) {
        String checkoutType = row.get("checkoutType");
        String firstName = row.get("firstName");
        String lastName = row.get("lastName");
        String email = RandomDataCreator.getUniqueEmail(row.get("emailPrefix"));

        if ("LOGGED_IN".equalsIgnoreCase(checkoutType)) {
            pages.common.clickRegister();
            pages.register.registerUser(
                    firstName,
                    lastName,
                    email,
                    RandomDataCreator.getPassword(10),
                    false,
                    true);
            assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
        }

        addProductAndTrack(row.get("product1"), Integer.parseInt(row.get("qty1")));
        String product2 = row.get("product2");
        int qty2 = Integer.parseInt(row.get("qty2"));
        if (product2 != null && !product2.isBlank() && qty2 > 0) {
            addProductAndTrack(product2, qty2);
        }

        pages.common.clickShoppingCart();
        assertProductMapListsMatch(
                pages.cart.getCartItemsAsBasicMapList(),
                pages.context.getCartBasicMapList(),
                "Cart items before checkout must match stored Cart Map list");
        pages.cart.getCartItems().forEach(
                item -> pages.context.syncCartItemTotal(item.getProductName(), item.getTotalPrice()));

        pages.cart.clickCheckout();
        assertThat(page).hasURL(Pattern.compile(PageRoute.CHECKOUT.getRouteParam()));
        assertThat(pages.checkout.getHeadingLocator())
                .hasText(PageRoute.CHECKOUT.getExpectedTitle());

        if ("GUEST".equalsIgnoreCase(checkoutType)) {
            pages.checkout.fillGuestDetailsAndSave(
                    firstName,
                    lastName,
                    email,
                    row.get("company"),
                    row.get("address1"),
                    row.get("address2"),
                    row.get("city"),
                    row.get("postcode"),
                    row.get("countryId"),
                    row.get("zoneId"));
            assertThat(pages.common.getSuccessAlertLocator())
                    .containsText(AlertMessage.GUEST_SAVED.getText());
        } else {
            pages.checkout.fillLoggedInShippingAddressAndSave(
                    firstName,
                    lastName,
                    row.get("company"),
                    row.get("address1"),
                    row.get("address2"),
                    row.get("city"),
                    row.get("postcode"),
                    row.get("countryId"),
                    row.get("zoneId"));
            assertThat(pages.common.getSuccessAlertLocator())
                    .containsText(AlertMessage.SHIPPING_ADDRESS_SAVED.getText());
        }

        pages.common.dismissAlertIfVisible();
        pages.checkout.selectFlatRateShippingMethod();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.SHIPPING_METHOD_SAVED.getText());

        pages.common.dismissAlertIfVisible();
        pages.checkout.selectCashOnDeliveryPaymentMethod();
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.PAYMENT_METHOD_SAVED.getText());

        pages.checkout.enterOrderComment(row.get("comment"));

        assertProductMapListsMatch(
                pages.checkout.getOrderSummaryItemsAsMapList(),
                pages.context.getCartCheckoutMapList(),
                "Checkout order summary must match stored Cart Map list");
        Assert.assertFalse(pages.checkout.getConfirmTotalByLabel("Sub-Total").isEmpty());
        Assert.assertFalse(pages.checkout.getConfirmTotalByLabel("Flat Shipping Rate").isEmpty());
        Assert.assertFalse(pages.checkout.getConfirmTotalByLabel("Total").isEmpty());

        pages.checkout.clickConfirmOrder();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ORDER_SUCCESS.getRouteParam()));
        assertThat(pages.checkout.getHeadingLocator())
                .hasText(PageRoute.ORDER_SUCCESS.getExpectedTitle());
    }

    @Test(groups = { "regression", "functional", "negative", "boundary", "critical" })
    public void verifyAddressAndPostcodeValidation() {
        registerFreshUser("chkval");
        addProductAndTrack("iPhone", 1);

        pages.common.clickShoppingCart();
        pages.cart.clickCheckout();

        pages.checkout.submitEmptyLoggedInShippingAddress();
        assertThat(pages.checkout.getShippingFirstNameErrorLocator()).isVisible();
        assertThat(pages.checkout.getShippingAddress1ErrorLocator()).isVisible();
        assertThat(pages.checkout.getShippingCityErrorLocator()).isVisible();
        assertThat(pages.checkout.getShippingPostcodeErrorLocator())
                .hasText(AlertMessage.POSTCODE_ERROR.getText());
        assertThat(pages.checkout.getConfirmOrderButtonLocator()).isDisabled();

        // 1-char postcode boundary check
        pages.checkout.fillLoggedInShippingAddress(
                "John", "Doe", "", "123 Baker St", "", "London", "1", "222", "3553");
        assertThat(pages.checkout.getShippingPostcodeErrorLocator())
                .hasText(AlertMessage.POSTCODE_ERROR.getText());
    }

    @Test(groups = { "regression", "functional", "negative" })
    public void verifyEmptyCartRedirectsFromCheckout() {
        String baseUrl = ConfigReader.getProperty("url");
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }
        page.navigate(baseUrl + "index.php?" + PageRoute.CHECKOUT.getRouteParam());
        assertThat(page).hasURL(Pattern.compile(PageRoute.CART.getRouteParam()));
        assertThat(pages.cart.getEmptyCartMessageLocator())
                .hasText(AlertMessage.EMPTY_CART.getText());
    }

    @Test(groups = { "regression", "functional" })
    public void verifyCheckoutPaymentTermsAvailability() {
        addProductAndTrack("iPhone", 1);
        pages.common.clickShoppingCart();
        pages.cart.clickCheckout();

        // Verify Register-mode Privacy Policy switch exists while #checkout-payment has no separate T&C checkbox
        assertThat(pages.checkout.getRegisterAgreeCheckboxLocator()).isVisible();
        Assert.assertFalse(pages.checkout.hasPaymentTermsCheckbox(),
                "No separate Terms & Conditions checkbox is configured in #checkout-payment");
    }

    private void registerFreshUser(String prefix) {
        pages.common.clickRegister();
        pages.register.registerUser(
                RandomDataCreator.getRandomFirstName(),
                RandomDataCreator.getRandomLastName(),
                RandomDataCreator.getUniqueEmail(prefix),
                RandomDataCreator.getPassword(10),
                false,
                true);
        assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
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
