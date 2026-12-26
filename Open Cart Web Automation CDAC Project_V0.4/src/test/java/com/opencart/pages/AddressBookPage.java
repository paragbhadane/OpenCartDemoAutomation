package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Address Book list and Add/Edit Address form.
 */
public class AddressBookPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator ADDRESS_ROWS;
    private final Locator EMPTY_MESSAGE;
    private final Locator NEW_ADDRESS_BUTTON;
    private final Locator BACK_BUTTON;

    private final Locator FIRST_NAME_INPUT;
    private final Locator LAST_NAME_INPUT;
    private final Locator COMPANY_INPUT;
    private final Locator ADDRESS_1_INPUT;
    private final Locator ADDRESS_2_INPUT;
    private final Locator CITY_INPUT;
    private final Locator POSTCODE_INPUT;
    private final Locator COUNTRY_SELECT;
    private final Locator ZONE_SELECT;
    private final Locator DEFAULT_YES_RADIO;
    private final Locator DEFAULT_NO_RADIO;
    private final Locator FORM_CONTINUE_BUTTON;

    private final Locator FIRST_NAME_ERROR;
    private final Locator LAST_NAME_ERROR;
    private final Locator ADDRESS_1_ERROR;
    private final Locator CITY_ERROR;
    private final Locator POSTCODE_ERROR;
    private final Locator ZONE_ERROR;

    public AddressBookPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        ADDRESS_ROWS = page.locator("#address table tbody tr, #content table tbody tr");
        EMPTY_MESSAGE = page.locator("#address p, #content > p").first();
        NEW_ADDRESS_BUTTON = page.locator("#content a[href*='route=account/address.form'].btn.btn-primary")
                .filter(new Locator.FilterOptions().setHasText("New Address"));
        BACK_BUTTON = page.locator("#content a.btn.btn-light");

        FIRST_NAME_INPUT = page.locator("#input-firstname");
        LAST_NAME_INPUT = page.locator("#input-lastname");
        COMPANY_INPUT = page.locator("#input-company");
        ADDRESS_1_INPUT = page.locator("#input-address-1");
        ADDRESS_2_INPUT = page.locator("#input-address-2");
        CITY_INPUT = page.locator("#input-city");
        POSTCODE_INPUT = page.locator("#input-postcode");
        COUNTRY_SELECT = page.locator("#input-country");
        ZONE_SELECT = page.locator("#input-zone");
        DEFAULT_YES_RADIO = page.locator("#input-default-yes");
        DEFAULT_NO_RADIO = page.locator("#input-default-no");
        FORM_CONTINUE_BUTTON = page.locator("#form-address button[type='submit'], #content form button[type='submit']").first();

        FIRST_NAME_ERROR = page.locator("#error-firstname");
        LAST_NAME_ERROR = page.locator("#error-lastname");
        ADDRESS_1_ERROR = page.locator("#error-address-1");
        CITY_ERROR = page.locator("#error-city");
        POSTCODE_ERROR = page.locator("#error-postcode");
        ZONE_ERROR = page.locator("#error-zone");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getEmptyMessageLocator() {
        return EMPTY_MESSAGE;
    }

    public int getAddressCount() {
        return elements.getCount(ADDRESS_ROWS);
    }

    public Locator getAddressRowContaining(String text) {
        return ADDRESS_ROWS.filter(new Locator.FilterOptions().setHasText(text)).first();
    }

    public Locator getFirstNameErrorLocator() {
        return FIRST_NAME_ERROR;
    }

    public Locator getAddressRowsLocator() {
        return ADDRESS_ROWS;
    }

    public Locator getLastNameErrorLocator() {
        return LAST_NAME_ERROR;
    }

    public Locator getAddress1ErrorLocator() {
        return ADDRESS_1_ERROR;
    }

    public Locator getCityErrorLocator() {
        return CITY_ERROR;
    }

    public Locator getPostcodeErrorLocator() {
        return POSTCODE_ERROR;
    }

    public Locator getZoneErrorLocator() {
        return ZONE_ERROR;
    }

    public void clickNewAddress() {
        Log.info("Clicking New Address button");
        elements.click(NEW_ADDRESS_BUTTON);
    }

    public void clickEditAddress(String matchingText) {
        Log.info("Clicking Edit on address matching: " + matchingText);
        elements.click(getAddressRowContaining(matchingText).locator("a.btn.btn-primary"));
    }

    public void clickDeleteAddress(String matchingText) {
        Log.info("Clicking Delete on address matching: " + matchingText);
        elements.click(getAddressRowContaining(matchingText).locator("a.btn.btn-danger"));
    }

    public void submitEmptyAddressForm() {
        Log.info("Submitting empty address form");
        elements.click(FORM_CONTINUE_BUTTON);
    }

    public void saveAddress(
            String firstName,
            String lastName,
            String company,
            String address1,
            String address2,
            String city,
            String postcode,
            String countryId,
            String zoneId,
            boolean setDefault) {
        Log.info("Saving address for city: " + city);
        elements.enterText(FIRST_NAME_INPUT, firstName);
        elements.enterText(LAST_NAME_INPUT, lastName);
        if (company != null) {
            elements.enterText(COMPANY_INPUT, company);
        }
        elements.enterText(ADDRESS_1_INPUT, address1);
        if (address2 != null) {
            elements.enterText(ADDRESS_2_INPUT, address2);
        }
        elements.enterText(CITY_INPUT, city);
        elements.enterText(POSTCODE_INPUT, postcode);
        elements.selectByValue(COUNTRY_SELECT, countryId);
        ZONE_SELECT.locator("option[value='" + zoneId + "']").waitFor(
                new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        elements.selectByValue(ZONE_SELECT, zoneId);
        if (setDefault) {
            elements.selectRadio(DEFAULT_YES_RADIO);
        } else {
            elements.selectRadio(DEFAULT_NO_RADIO);
        }
        elements.click(FORM_CONTINUE_BUTTON);
    }

    public void clickBack() {
        elements.click(BACK_BUTTON);
    }
}
