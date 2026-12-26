package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.CategoryName;
import com.opencart.enums.PageRoute;
import com.opencart.enums.SortOption;

/**
 * Module 5: Product Search positive, negative, boundary, filter, sorting, and navigation tests.
 */
public class SearchTest extends BaseTest {

    @Test(dataProvider = "searchData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "negative", "crossbrowser" })
    public void verifySearchScenarios(Map<String, String> row) {
        String keyword = row.get("keyword");
        String trimmedKeyword = keyword.trim();
        boolean expectedMatch = Boolean.parseBoolean(row.get("expectedMatch"));

        pages.common.searchProduct(keyword);
        assertThat(page).hasURL(Pattern.compile(PageRoute.SEARCH.getRouteParam()));
        if (!trimmedKeyword.isEmpty()) {
            assertThat(pages.searchResults.getHeadingLocator()).containsText(trimmedKeyword);
        }

        if (expectedMatch) {
            int minExpected = Integer.parseInt(row.get("minResultCount"));
            assertThat(pages.searchResults.getResultsSectionHeadingLocator()).isVisible();
            int actualCount = pages.searchResults.getResultCount();
            Assert.assertTrue(actualCount >= minExpected,
                    "Expected >= " + minExpected + " results for '" + keyword + "', found " + actualCount);

            List<String> productNames = pages.searchResults.getResultProductNames();
            for (String name : productNames) {
                Assert.assertTrue(name.toLowerCase().contains(trimmedKeyword.toLowerCase()),
                        "Result '" + name + "' should match '" + trimmedKeyword + "'");
            }
        } else {
            Assert.assertEquals(pages.searchResults.getResultCount(), 0);
            assertThat(pages.searchResults.getNoResultsMessageLocator())
                    .hasText(row.get("expectedMessage"));
        }
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifySearchWithCategoryFilterAndDescription() {
        pages.common.searchProduct("Intel");
        pages.searchResults.searchWithCategoryAndDescription(
                "Intel", CategoryName.DESKTOPS.getPathId(), true, true);

        assertThat(page).hasURL(Pattern.compile("category_id=" + CategoryName.DESKTOPS.getPathId()));
        assertThat(page).hasURL(Pattern.compile("description=1"));
        Assert.assertTrue(pages.searchResults.getResultCount() > 0,
                "Description search inside Desktops for 'Intel' should return results");
    }

    @Test(groups = { "smoke", "regression", "functional", "positive", "critical" })
    public void verifyProductNavigationFromSearchResults() {
        pages.common.searchProduct("MacBook");
        pages.searchResults.openProduct("MacBook");

        assertThat(page).hasURL(Pattern.compile(PageRoute.PRODUCT.getRouteParam()));
        assertThat(pages.productDetails.getProductTitleLocator()).hasText("MacBook");
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifySearchSortingAndLimit() {
        pages.common.searchProduct("MacBook");

        pages.searchResults.switchToListView();
        assertThat(pages.searchResults.getProductListContainerLocator())
                .hasClass(Pattern.compile("product-list"));
        pages.searchResults.switchToGridView();

        pages.searchResults.sortBy(SortOption.PRICE_ASC);
        assertThat(page).hasURL(Pattern.compile("sort="));
        Assert.assertEquals(pages.searchResults.getResultCount(), 3);

        pages.searchResults.selectLimit("25");
        assertThat(page).hasURL(Pattern.compile("limit=25"));
        Assert.assertEquals(pages.searchResults.getResultCount(), 3);
    }
}
