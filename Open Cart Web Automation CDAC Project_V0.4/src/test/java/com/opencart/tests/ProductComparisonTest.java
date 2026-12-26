package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.config.ConfigReader;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;

/**
 * Module 10: Product Comparison tests covering comparison details, duplicate handling,
 * 4-product comparison cap, Add to Cart, removal, and empty comparison state.
 */
public class ProductComparisonTest extends BaseTest {

    @Test(dataProvider = "compareData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive" })
    public void verifyCompareMultipleProductsAndDetails(Map<String, String> row) {
        String firstProduct = row.get("firstProduct");
        String secondProduct = row.get("secondProduct");

        addToCompareViaSearch(firstProduct);
        addToCompareViaSearch(secondProduct);

        pages.common.clickLinkInsideAlert("product comparison");
        assertThat(page).hasURL(Pattern.compile(PageRoute.COMPARE.getRouteParam()));
        assertThat(pages.compare.getHeadingLocator())
                .hasText(PageRoute.COMPARE.getExpectedTitle());

        List<String> comparedNames = pages.compare.getComparedProductNames();
        Assert.assertEquals(comparedNames.size(), 2);
        Assert.assertTrue(comparedNames.contains(firstProduct));
        Assert.assertTrue(comparedNames.contains(secondProduct));
        assertThat(pages.compare.getCompareTableLocator()).containsText("Brand");
        assertThat(pages.compare.getCompareTableLocator()).containsText("Availability");
    }

    @Test(groups = { "regression", "functional", "boundary" })
    public void verifyDuplicateAndComparisonLimit() {
        // Duplicate add keeps 1 column
        addToCompareViaSearch("MacBook");
        addToCompareViaSearch("MacBook");
        pages.common.clickLinkInsideAlert("product comparison");
        Assert.assertEquals(pages.compare.getComparedProductNames().size(), 1);

        // Adding 4 more products (total 5) evicts oldest ("MacBook"), capping at 4
        addToCompareViaSearch("iPhone");
        addToCompareViaSearch("MacBook Air");
        addToCompareViaSearch("MacBook Pro");
        addToCompareViaSearch("iMac");
        pages.common.clickLinkInsideAlert("product comparison");

        List<String> compared = pages.compare.getComparedProductNames();
        Assert.assertEquals(compared.size(), 4, "OpenCart comparison table must cap at 4 products");
        Assert.assertFalse(compared.contains("MacBook"), "Oldest product should be evicted on 5th add");
        Assert.assertTrue(compared.contains("iMac"));
    }

    @Test(dataProvider = "compareData", dataProviderClass = TestDataProvider.class,
            groups = { "regression", "functional", "positive" })
    public void verifyCompareAddToCartRemoveAndEmptyState(Map<String, String> row) {
        String firstProduct = row.get("firstProduct");
        String secondProduct = row.get("secondProduct");

        addToCompareViaSearch(firstProduct);
        addToCompareViaSearch(secondProduct);
        pages.common.clickLinkInsideAlert("product comparison");

        pages.compare.addToCart(firstProduct);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.CART_ADDED_PREFIX.getText());
        assertThat(pages.common.getHeaderCartButtonLocator()).containsText("1 item(s)");

        pages.compare.removeProduct(firstProduct);
        pages.compare.removeProduct(secondProduct);
        assertThat(pages.compare.getEmptyCompareMessageLocator())
                .hasText(AlertMessage.EMPTY_COMPARE.getText());
    }

    @Test(groups = { "regression", "functional", "negative" })
    public void verifyEmptyComparePageDirectly() {
        String baseUrl = ConfigReader.getProperty("url");
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }
        page.navigate(baseUrl + "index.php?" + PageRoute.COMPARE.getRouteParam());
        assertThat(pages.compare.getEmptyCompareMessageLocator())
                .hasText(AlertMessage.EMPTY_COMPARE.getText());
    }

    private void addToCompareViaSearch(String productName) {
        pages.common.searchProduct(productName);
        pages.searchResults.addProductToCompare(productName);
        assertThat(pages.common.getSuccessAlertLocator())
                .containsText(AlertMessage.COMPARE_ADDED_PREFIX.getText());
    }
}
