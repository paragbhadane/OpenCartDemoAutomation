package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;

/**
 * Module 13 (Contact Us): Contact Us page navigation, store card, validation errors, and submission.
 */
public class ContactUsTest extends BaseTest {

    @Test(dataProvider = "contactUsData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "regression", "functional", "positive", "negative" })
    public void verifyContactUsScenarios(Map<String, String> row) {
        pages.common.clickFooterLink("Contact Us");
        assertThat(page).hasURL(Pattern.compile(PageRoute.CONTACT_US.getRouteParam()));
        assertThat(pages.contactUs.getHeadingLocator())
                .hasText(PageRoute.CONTACT_US.getExpectedTitle());
        assertThat(pages.contactUs.getStoreLocationCardLocator()).containsText("Your Store");

        pages.contactUs.submitEnquiry(
                row.get("name"),
                row.get("email"),
                row.get("enquiry"));

        boolean isValid = Boolean.parseBoolean(row.get("isValid"));
        if (isValid) {
            assertThat(page).hasURL(Pattern.compile(PageRoute.CONTACT_SUCCESS.getRouteParam()));
            assertThat(pages.contactUs.getContentLocator())
                    .containsText(AlertMessage.CONTACT_SUCCESS.getText());
        } else {
            assertThat(pages.contactUs.getNameErrorLocator())
                    .hasText(AlertMessage.CONTACT_NAME_ERROR.getText());
            assertThat(pages.contactUs.getEmailErrorLocator())
                    .hasText(AlertMessage.CONTACT_EMAIL_ERROR.getText());
            assertThat(pages.contactUs.getEnquiryErrorLocator())
                    .hasText(AlertMessage.CONTACT_ENQUIRY_ERROR.getText());
        }
    }
}
