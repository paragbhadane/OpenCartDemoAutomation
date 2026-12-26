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
 * Module 12 (Address Book): Empty state, address form validations, add, edit,
 * default address selection, delete, and minimum-one-address guard.
 */
public class AddressBookTest extends BaseTest {

    @Test(groups = { "regression", "functional", "negative" })
    public void verifyEmptyStateAndFormValidation() {
        registerAndOpenAddressBook("addrempty");

        assertThat(pages.addressBook.getEmptyMessageLocator())
                .hasText(AlertMessage.ADDRESS_EMPTY.getText());

        pages.addressBook.clickNewAddress();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ADDRESS_FORM.getRouteParam()));

        pages.addressBook.submitEmptyAddressForm();
        assertThat(pages.addressBook.getFirstNameErrorLocator())
                .hasText(AlertMessage.FIRSTNAME_ERROR.getText());
        assertThat(pages.addressBook.getLastNameErrorLocator())
                .hasText(AlertMessage.LASTNAME_ERROR.getText());
        assertThat(pages.addressBook.getAddress1ErrorLocator())
                .hasText(AlertMessage.ADDRESS_1_ERROR.getText());
        assertThat(pages.addressBook.getCityErrorLocator())
                .hasText(AlertMessage.CITY_ERROR.getText());
        assertThat(pages.addressBook.getPostcodeErrorLocator())
                .hasText(AlertMessage.POSTCODE_ERROR.getText());
        assertThat(pages.addressBook.getZoneErrorLocator())
                .hasText(AlertMessage.ZONE_ERROR.getText());
    }

    @Test(dataProvider = "addressBookData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "regression", "functional", "positive", "negative", "critical" })
    public void verifyAddressBookCrudAndLastDeleteGuard(Map<String, String> row) {
        registerAndOpenAddressBook("addrcrud");

        // Add first address
        pages.addressBook.clickNewAddress();
        pages.addressBook.saveAddress(
                row.get("firstName"),
                row.get("lastName"),
                row.get("company"),
                row.get("address1"),
                row.get("address2"),
                row.get("city"),
                row.get("postcode"),
                row.get("countryId"),
                row.get("zoneId"),
                false);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.ADDRESS_ADDED.getText());
        assertThat(pages.addressBook.getAddressRowsLocator()).hasCount(1);
        pages.common.dismissAlertIfVisible();

        // Add second address and mark as default
        pages.addressBook.clickNewAddress();
        pages.addressBook.saveAddress(
                "Second",
                "User",
                "Second Co",
                "99 Oxford Street",
                "",
                "Bristol",
                "BS1 1AA",
                row.get("countryId"),
                row.get("zoneId"),
                true);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.ADDRESS_ADDED.getText());
        assertThat(pages.addressBook.getAddressRowsLocator()).hasCount(2);
        pages.common.dismissAlertIfVisible();

        // Edit first address
        pages.addressBook.clickEditAddress(row.get("city"));
        pages.addressBook.saveAddress(
                row.get("firstName"),
                row.get("lastName"),
                row.get("company"),
                row.get("address1"),
                row.get("address2"),
                row.get("editCity"),
                row.get("editPostcode"),
                row.get("countryId"),
                row.get("zoneId"),
                false);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.ADDRESS_UPDATED.getText());
        assertThat(pages.addressBook.getAddressRowContaining(row.get("editCity"))).isVisible();
        pages.common.dismissAlertIfVisible();

        // Attempt to delete the default address while another exists -> blocked
        pages.addressBook.clickDeleteAddress("Bristol");
        assertThat(pages.common.getDangerAlertLocator())
                .containsText(AlertMessage.ADDRESS_DEFAULT_REQUIRED.getText());
        pages.common.dismissAlertIfVisible();

        // Delete the non-default address (leaves 1)
        pages.addressBook.clickDeleteAddress(row.get("editCity"));
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.ADDRESS_DELETED.getText());
        assertThat(pages.addressBook.getAddressRowsLocator()).hasCount(1);
        pages.common.dismissAlertIfVisible();

        // Attempt to delete last remaining address -> blocked by minimum-one-address rule
        pages.addressBook.clickDeleteAddress("Bristol");
        assertThat(pages.common.getDangerAlertLocator())
                .containsText(AlertMessage.ADDRESS_MIN_ONE.getText());
    }

    private void registerAndOpenAddressBook(String prefix) {
        pages.common.clickRegister();
        pages.register.registerUser(
                RandomDataCreator.getRandomFirstName(),
                RandomDataCreator.getRandomLastName(),
                RandomDataCreator.getUniqueEmail(prefix),
                RandomDataCreator.getPassword(10),
                false,
                true);
        assertThat(page).hasURL(Pattern.compile(PageRoute.REGISTER_SUCCESS.getRouteParam()));
        pages.register.clickSuccessContinue();
        pages.account.clickAddressBook();
        assertThat(page).hasURL(Pattern.compile(PageRoute.ADDRESS_BOOK.getRouteParam()));
    }
}
