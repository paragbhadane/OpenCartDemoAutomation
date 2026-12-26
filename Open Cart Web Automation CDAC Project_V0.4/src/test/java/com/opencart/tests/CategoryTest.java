package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Arrays;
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
 * Module 6: Product Category navigation, sorting, display limits, list/grid views, pagination, and breadcrumbs.
 */
public class CategoryTest extends BaseTest {

    @Test(dataProvider = "categoryData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "negative", "crossbrowser" })
    public void verifyCategoryNavigationScenarios(Map<String, String> row) {
        CategoryName parent = resolveCategory(row.get("parentCategory"));
        String subName = row.get("subCategory");
        CategoryName sub = (subName == null || subName.isBlank()) ? null : resolveCategory(subName);
        CategoryName target = (sub != null) ? sub : parent;

        pages.common.navigateToCategory(parent, sub);

        assertThat(page).hasURL(Pattern.compile(PageRoute.CATEGORY.getRouteParam()));
        assertThat(page).hasURL(Pattern.compile("path=" + target.getPathId() + "(&|$)"));
        assertThat(pages.category.getActiveSidebarCategoryLocator())
                .containsText(target.getDisplayName());
        if (sub == null) {
            assertThat(pages.category.getHeadingLocator()).hasText(row.get("expectedHeading"));
        }

        boolean hasProducts = Boolean.parseBoolean(row.get("hasProducts"));
        if (hasProducts) {
            Assert.assertTrue(pages.category.getProductCount() > 0);
        } else {
            Assert.assertEquals(pages.category.getProductCount(), 0);
            assertThat(pages.category.getEmptyCategoryMessageLocator())
                    .hasText(row.get("expectedEmptyMessage"));
        }
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyCategorySortingOptions() {
        pages.common.navigateToCategory(CategoryName.DESKTOPS);

        pages.category.sortBy(SortOption.NAME_ASC);
        assertThat(page).hasURL(Pattern.compile("sort=pd\\.name"));
        assertThat(page).hasURL(Pattern.compile("order=ASC"));
        List<String> ascNames = pages.category.getProductNames();
        Assert.assertTrue(ascNames.get(0).compareToIgnoreCase(ascNames.get(1)) <= 0);

        pages.category.sortBy(SortOption.PRICE_ASC);
        assertThat(page).hasURL(Pattern.compile("sort=p\\.price"));
        assertThat(page).hasURL(Pattern.compile("order=ASC"));

        pages.category.sortBy(SortOption.RATING_DESC);
        assertThat(page).hasURL(Pattern.compile("sort=rating"));

        pages.category.sortBy(SortOption.MODEL_ASC);
        assertThat(page).hasURL(Pattern.compile("sort=p\\.model"));
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyGridListLimitAndPagination() {
        pages.common.navigateToCategory(CategoryName.DESKTOPS);

        pages.category.switchToListView();
        assertThat(pages.category.getProductListContainerLocator())
                .hasClass(Pattern.compile("product-list"));
        pages.category.switchToGridView();

        // Default limit 10 on 12 products renders 2 pages
        Assert.assertEquals(pages.category.getProductCount(), 10);
        assertThat(pages.category.getPaginationLocator()).isVisible();

        pages.category.clickPaginationPage("2");
        assertThat(page).hasURL(Pattern.compile("page=2"));
        Assert.assertEquals(pages.category.getProductCount(), 2);

        pages.category.selectLimit("25");
        assertThat(page).hasURL(Pattern.compile("limit=25"));
        Assert.assertEquals(pages.category.getProductCount(), 12);
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyBreadcrumbNavigation() {
        pages.common.navigateToCategory(CategoryName.DESKTOPS);
        List<String> breadcrumbs = pages.common.getBreadcrumbTexts();
        Assert.assertTrue(breadcrumbs.stream().anyMatch(b -> b.contains("Desktops")));

        pages.common.clickBreadcrumbHome();
        assertThat(page).hasTitle(PageRoute.HOME.getExpectedTitle());
    }

    private CategoryName resolveCategory(String displayName) {
        return Arrays.stream(CategoryName.values())
                .filter(c -> c.getDisplayName().equalsIgnoreCase(displayName.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + displayName));
    }
}
