package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;

/**
 * Module 13 (Information & Extras Pages): Verifies footer links, URLs, titles, and headings
 * for About Us, Privacy Policy, Terms & Conditions, Delivery Information, Site Map, Brands, Specials, Gift Certificates.
 */
public class NavigationTest extends BaseTest {

    @Test(dataProvider = "informationPagesData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "crossbrowser" })
    public void verifyAllFooterInformationAndExtrasPages(Map<String, String> row) {
        String linkText = row.get("linkText");
        String expectedRoute = row.get("expectedRoute");
        String expectedTitle = row.get("expectedTitle");
        String headingTag = row.get("headingTag");

        pages.common.clickFooterLink(linkText);

        assertThat(page).hasURL(Pattern.compile(expectedRoute));
        assertThat(page).hasTitle(expectedTitle);
        assertThat(pages.information.getHeadingLocator(headingTag)).hasText(expectedTitle);
    }
}
