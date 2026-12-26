package com.opencart.pages;

import java.util.List;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.enums.SortOption;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart Category and Subcategory listing pages.
 * Note: OpenCart 4 renders the category heading inside #content h2.
 */
public class CategoryPage extends BasePage {

    private final Locator CATEGORY_HEADING;
    private final Locator SIDEBAR_CATEGORY_LINKS;
    private final Locator ACTIVE_SIDEBAR_CATEGORY_LINK;
    private final Locator PRODUCT_LIST_CONTAINER;
    private final Locator PRODUCT_CARDS;
    private final Locator LIST_VIEW_BUTTON;
    private final Locator GRID_VIEW_BUTTON;
    private final Locator SORT_SELECT;
    private final Locator COMPARE_TOTAL_LINK;
    private final Locator EMPTY_CATEGORY_MESSAGE;
    private final Locator EMPTY_CONTINUE_BUTTON;

    public CategoryPage(Page page) {
        super(page);
        CATEGORY_HEADING = page.locator("#content > h2").first();
        SIDEBAR_CATEGORY_LINKS = page.locator("aside#column-left .list-group a");
        ACTIVE_SIDEBAR_CATEGORY_LINK = page.locator("aside#column-left .list-group a.active").last();
        PRODUCT_LIST_CONTAINER = page.locator("#product-list");
        PRODUCT_CARDS = page.locator("#product-list .product-thumb");
        LIST_VIEW_BUTTON = page.locator("#button-list");
        GRID_VIEW_BUTTON = page.locator("#button-grid");
        SORT_SELECT = page.locator("#input-sort");
        COMPARE_TOTAL_LINK = page.locator("#compare-total");
        EMPTY_CATEGORY_MESSAGE = page.locator("#content > p");
        EMPTY_CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");
    }

    public Locator getHeadingLocator() {
        return CATEGORY_HEADING;
    }

    public Locator getActiveSidebarCategoryLocator() {
        return ACTIVE_SIDEBAR_CATEGORY_LINK;
    }

    public Locator getProductListContainerLocator() {
        return PRODUCT_LIST_CONTAINER;
    }

    public Locator getEmptyCategoryMessageLocator() {
        return EMPTY_CATEGORY_MESSAGE;
    }

    public int getProductCount() {
        return elements.getCount(PRODUCT_CARDS);
    }

    public List<String> getProductNames() {
        return PRODUCT_CARDS.locator(".description h4 a").allInnerTexts();
    }

    public void clickSidebarCategory(String categoryPrefix) {
        Log.info("Clicking sidebar category: " + categoryPrefix);
        Locator link = SIDEBAR_CATEGORY_LINKS.filter(new Locator.FilterOptions().setHasText(
                Pattern.compile("^\\s*(-\\s*)?" + escapeRegex(categoryPrefix) + "\\s*\\(")));
        elements.click(link.first());
    }

    public void switchToListView() {
        Log.info("Switching category listing to List view");
        elements.click(LIST_VIEW_BUTTON);
    }

    public void switchToGridView() {
        Log.info("Switching category listing to Grid view");
        elements.click(GRID_VIEW_BUTTON);
    }

    public void sortBy(SortOption option) {
        Log.info("Sorting category listing by: " + option.getVisibleText());
        elements.selectByText(SORT_SELECT, option.getVisibleText());
    }

    public void openProduct(String productName) {
        Log.info("Opening product from category listing: " + productName);
        Locator link = PRODUCT_CARDS.locator(".description h4 a").filter(
                new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(productName) + "\\s*$")));
        elements.click(link.first());
    }

    public void clickCompareTotalLink() {
        elements.click(COMPARE_TOTAL_LINK);
    }

    public void clickEmptyContinue() {
        elements.click(EMPTY_CONTINUE_BUTTON);
    }

    public void selectLimit(String limitText) {
        Log.info("Selecting category display limit: " + limitText);
        elements.selectByText(page.locator("#input-limit"), limitText);
    }

    public List<String> getProductPrices() {
        return PRODUCT_CARDS.locator(".price .price-new").allInnerTexts();
    }

    public Locator getPaginationLocator() {
        return page.locator("ul.pagination");
    }

    public void clickPaginationPage(String pageText) {
        Log.info("Clicking pagination link: " + pageText);
        Locator link = page.locator("ul.pagination a.page-link").filter(
                new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(pageText) + "\\s*$")));
        elements.click(link.first());
    }
}
