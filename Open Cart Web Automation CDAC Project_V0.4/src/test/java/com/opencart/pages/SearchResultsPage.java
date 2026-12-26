package com.opencart.pages;

import java.util.List;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.enums.SortOption;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Product Search and Search Results Page.
 */
public class SearchResultsPage extends BasePage {

    private final Locator PAGE_HEADING;
    private final Locator CRITERIA_KEYWORDS_INPUT;
    private final Locator CRITERIA_CATEGORY_SELECT;
    private final Locator CRITERIA_SUBCATEGORY_CHECKBOX;
    private final Locator CRITERIA_DESCRIPTION_CHECKBOX;
    private final Locator CRITERIA_SEARCH_BUTTON;
    private final Locator RESULTS_SECTION_HEADING;
    private final Locator PRODUCT_LIST_CONTAINER;
    private final Locator PRODUCT_CARDS;
    private final Locator LIST_VIEW_BUTTON;
    private final Locator GRID_VIEW_BUTTON;
    private final Locator SORT_SELECT;
    private final Locator LIMIT_SELECT;
    private final Locator COMPARE_TOTAL_LINK;
    private final Locator NO_RESULTS_MESSAGE;

    public SearchResultsPage(Page page) {
        super(page);
        PAGE_HEADING = page.locator("#content h1");
        CRITERIA_KEYWORDS_INPUT = page.locator("#input-search");
        CRITERIA_CATEGORY_SELECT = page.locator("#input-category");
        CRITERIA_SUBCATEGORY_CHECKBOX = page.locator("#input-sub-category");
        CRITERIA_DESCRIPTION_CHECKBOX = page.locator("#input-description");
        CRITERIA_SEARCH_BUTTON = page.locator("#button-search");
        RESULTS_SECTION_HEADING = page.locator("#content h2");
        PRODUCT_LIST_CONTAINER = page.locator("#product-list");
        PRODUCT_CARDS = page.locator("#product-list .product-thumb");
        LIST_VIEW_BUTTON = page.locator("#button-list");
        GRID_VIEW_BUTTON = page.locator("#button-grid");
        SORT_SELECT = page.locator("#input-sort");
        LIMIT_SELECT = page.locator("#input-limit");
        COMPARE_TOTAL_LINK = page.locator("#compare-total");
        NO_RESULTS_MESSAGE = page.locator("#content > p");
    }

    public Locator getHeadingLocator() {
        return PAGE_HEADING;
    }

    public Locator getResultsSectionHeadingLocator() {
        return RESULTS_SECTION_HEADING;
    }

    public Locator getProductListContainerLocator() {
        return PRODUCT_LIST_CONTAINER;
    }

    public Locator getNoResultsMessageLocator() {
        return NO_RESULTS_MESSAGE;
    }

    public Locator getSubCategoryCheckboxLocator() {
        return CRITERIA_SUBCATEGORY_CHECKBOX;
    }

    public int getResultCount() {
        return elements.getCount(PRODUCT_CARDS);
    }

    public List<String> getResultProductNames() {
        return PRODUCT_CARDS.locator(".description h4 a").allInnerTexts();
    }

    public Locator getProductCard(String productName) {
        return PRODUCT_CARDS.filter(new Locator.FilterOptions().setHas(
                page.locator(".description h4 a").filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(productName) + "\\s*$")))));
    }

    public String getProductPrice(String productName) {
        return elements.getText(getProductCard(productName).first().locator(".price .price-new")).trim();
    }

    public void openProduct(String productName) {
        Log.info("Opening product from search results: " + productName);
        elements.click(getProductCard(productName).first().locator(".description h4 a"));
    }

    public void addProductToCart(String productName) {
        Log.info("Adding product to cart from search results: " + productName);
        elements.click(getProductCard(productName).first()
                .locator("button[formaction*='route=checkout/cart.add']"));
    }

    public void addProductToWishlist(String productName) {
        Log.info("Adding product to wishlist from search results: " + productName);
        elements.click(getProductCard(productName).first()
                .locator("button[formaction*='route=account/wishlist.add']"));
    }

    public void addProductToCompare(String productName) {
        Log.info("Adding product to compare from search results: " + productName);
        elements.click(getProductCard(productName).first()
                .locator("button[formaction*='route=product/compare.add']"));
    }

    public void searchWithCriteria(String keyword, boolean searchInDescription) {
        searchWithCategoryAndDescription(keyword, null, false, searchInDescription);
    }

    public void searchWithCategoryAndDescription(
            String keyword,
            String categoryValue,
            boolean searchInSubCategories,
            boolean searchInDescription) {
        Log.info("Refining search criteria: keyword=" + keyword + ", category=" + categoryValue);
        elements.enterText(CRITERIA_KEYWORDS_INPUT, keyword);
        if (categoryValue != null && !categoryValue.isBlank()) {
            elements.selectByValue(CRITERIA_CATEGORY_SELECT, categoryValue);
            if (searchInSubCategories) {
                elements.check(CRITERIA_SUBCATEGORY_CHECKBOX);
            } else {
                elements.uncheck(CRITERIA_SUBCATEGORY_CHECKBOX);
            }
        }
        if (searchInDescription) {
            elements.check(CRITERIA_DESCRIPTION_CHECKBOX);
        } else {
            elements.uncheck(CRITERIA_DESCRIPTION_CHECKBOX);
        }
        elements.click(CRITERIA_SEARCH_BUTTON);
    }

    public void switchToListView() {
        Log.info("Switching search results to List view");
        elements.click(LIST_VIEW_BUTTON);
    }

    public void switchToGridView() {
        Log.info("Switching search results to Grid view");
        elements.click(GRID_VIEW_BUTTON);
    }

    public void sortBy(SortOption option) {
        Log.info("Sorting search results by: " + option.getVisibleText());
        elements.selectByText(SORT_SELECT, option.getVisibleText());
    }

    public void selectLimit(String limitValue) {
        Log.info("Setting search results limit to: " + limitValue);
        elements.selectByText(LIMIT_SELECT, limitValue);
    }

    public void clickCompareTotalLink() {
        Log.info("Clicking Product Compare link on search page");
        elements.click(COMPARE_TOTAL_LINK);
    }
}
