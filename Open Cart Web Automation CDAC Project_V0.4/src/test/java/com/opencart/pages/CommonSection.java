package com.opencart.pages;

import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.opencart.base.BasePage;
import com.opencart.enums.AccountMenuOption;
import com.opencart.enums.CategoryName;
import com.opencart.enums.CurrencyType;
import com.opencart.utils.Log;

/**
 * Shared header, navigation bar, search box, currency switcher,
 * cart/wishlist counters, and toast alert section across all OpenCart pages.
 */
public class CommonSection extends BasePage {

    private final Locator LOGO_LINK;
    private final Locator LOGO_IMAGE;
    private final Locator CURRENCY_DROPDOWN;
    private final Locator MY_ACCOUNT_DROPDOWN;
    private final Locator WISHLIST_LINK;
    private final Locator SHOPPING_CART_LINK;
    private final Locator CHECKOUT_LINK;
    private final Locator SEARCH_INPUT;
    private final Locator SEARCH_BUTTON;
    private final Locator HEADER_CART_BUTTON;
    private final Locator HEADER_CART_EMPTY_TEXT;
    private final Locator TOP_NAV_ITEMS;
    private final Locator ALERT_CONTAINER;
    private final Locator SUCCESS_ALERT;
    private final Locator DANGER_ALERT;

    public CommonSection(Page page) {
        super(page);
        LOGO_LINK = page.locator("#logo a");
        LOGO_IMAGE = page.locator("#logo img[alt='Your Store']");
        CURRENCY_DROPDOWN = page.locator("form#form-currency a.dropdown-toggle");
        MY_ACCOUNT_DROPDOWN = page.locator("nav#top a.dropdown-toggle").filter(
                new Locator.FilterOptions().setHasText("My Account"));
        WISHLIST_LINK = page.locator("#wishlist-total");
        SHOPPING_CART_LINK = page.locator("nav#top a[title='Shopping Cart']");
        CHECKOUT_LINK = page.locator("nav#top a[title='Checkout']");
        SEARCH_INPUT = page.locator("#search input[name='search']");
        SEARCH_BUTTON = page.locator("#search button[type='button']");
        HEADER_CART_BUTTON = page.locator("#header-cart button.dropdown-toggle");
        HEADER_CART_EMPTY_TEXT = page.locator("#header-cart li.text-center");
        TOP_NAV_ITEMS = page.locator("#narbar-menu ul.navbar-nav > li.nav-item");
        ALERT_CONTAINER = page.locator("#alert .alert, .alert.alert-dismissible");
        SUCCESS_ALERT = page.locator("#alert .alert.alert-success, .alert.alert-success");
        DANGER_ALERT = page.locator("#alert .alert.alert-danger, .alert.alert-danger");
    }

    public Locator getLogoImageLocator() {
        return LOGO_IMAGE;
    }

    public Locator getSearchInputLocator() {
        return SEARCH_INPUT;
    }

    public Locator getWishlistLinkLocator() {
        return WISHLIST_LINK;
    }

    public Locator getHeaderCartButtonLocator() {
        return HEADER_CART_BUTTON;
    }

    public Locator getAlertLocator() {
        return ALERT_CONTAINER.first();
    }

    public Locator getSuccessAlertLocator() {
        return SUCCESS_ALERT.first();
    }

    public Locator getDangerAlertLocator() {
        return DANGER_ALERT.first();
    }

    public void clickLogo() {
        Log.info("Clicking store logo to navigate to Home page");
        elements.click(LOGO_LINK);
    }

    public void selectCurrency(CurrencyType currency) {
        Log.info("Switching currency to: " + currency.getCode());
        elements.click(CURRENCY_DROPDOWN);
        Locator option = page.locator("form#form-currency a.dropdown-item[href='" + currency.getCode() + "']");
        elements.click(option);
    }

    public String getActiveCurrencyText() {
        return elements.getText(CURRENCY_DROPDOWN).trim();
    }

    public void openMyAccountDropdown() {
        Log.info("Opening My Account dropdown");
        elements.click(MY_ACCOUNT_DROPDOWN);
    }

    private Locator accountMenuItem(AccountMenuOption option) {
        return page.locator("nav#top .dropdown-menu a.dropdown-item").filter(
                new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(option.getLabel()) + "\\s*$")));
    }

    public void selectAccountMenuOption(AccountMenuOption option) {
        openMyAccountDropdown();
        Log.info("Selecting My Account option: " + option.getLabel());
        elements.click(accountMenuItem(option));
    }

    public boolean isAccountOptionVisible(AccountMenuOption option) {
        openMyAccountDropdown();
        boolean visible = elements.isDisplayed(accountMenuItem(option));
        // Close dropdown cleanly
        elements.click(MY_ACCOUNT_DROPDOWN);
        return visible;
    }

    public void clickRegister() {
        selectAccountMenuOption(AccountMenuOption.REGISTER);
    }

    public void clickLogin() {
        selectAccountMenuOption(AccountMenuOption.LOGIN);
    }

    public void clickLogout() {
        selectAccountMenuOption(AccountMenuOption.LOGOUT);
    }

    public void clickMyAccount() {
        selectAccountMenuOption(AccountMenuOption.MY_ACCOUNT);
    }

    public void clickWishlist() {
        Log.info("Clicking top-bar Wish List link");
        elements.click(WISHLIST_LINK);
    }

    public void clickShoppingCart() {
        Log.info("Clicking top-bar Shopping Cart link");
        elements.click(SHOPPING_CART_LINK);
    }

    public void clickCheckout() {
        Log.info("Clicking top-bar Checkout link");
        elements.click(CHECKOUT_LINK);
    }

    public void searchProduct(String keyword) {
        Log.info("Searching for product: " + keyword);
        elements.enterText(SEARCH_INPUT, keyword);
        elements.click(SEARCH_BUTTON);
    }

    public String getHeaderCartSummary() {
        return elements.getText(HEADER_CART_BUTTON).trim();
    }

    public String getHeaderCartEmptyDropdownMessage() {
        elements.click(HEADER_CART_BUTTON);
        return elements.getText(HEADER_CART_EMPTY_TEXT).trim();
    }

    private Locator getTopCategoryLink(CategoryName parentCategory) {
        return TOP_NAV_ITEMS.locator("> a.nav-link").filter(
                new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(parentCategory.getDisplayName()) + "\\s*$")))
                .first();
    }

    /**
     * Opens a top-navigation category dropdown reliably even when concurrent browser
     * windows steal OS focus and dismiss CSS :hover state.
     */
    private void ensureCategoryDropdownOpen(Locator parentItem, Locator parentLink) {
        Locator dropdownMenu = parentItem.locator(".dropdown-menu");
        elements.hover(parentLink);
        String menuClass = elements.getAttribute(dropdownMenu, "class");
        if (!dropdownMenu.isVisible() || menuClass == null || !menuClass.contains("show")) {
            elements.click(parentLink);
        }
    }

    public void navigateToCategory(CategoryName parentCategory, CategoryName subCategory) {
        Locator parentLink = getTopCategoryLink(parentCategory);
        Locator parentItem = parentLink.locator("..");

        String classes = elements.getAttribute(parentItem, "class");
        boolean isDropdown = classes != null && classes.contains("dropdown");

        if (!isDropdown) {
            Log.info("Navigating to direct category: " + parentCategory.getDisplayName());
            elements.click(parentLink);
            return;
        }

        Log.info("Opening category dropdown: " + parentCategory.getDisplayName());
        ensureCategoryDropdownOpen(parentItem, parentLink);

        if (subCategory == null) {
            Log.info("Clicking Show All for category: " + parentCategory.getDisplayName());
            Locator showAll = parentItem.locator("a.see-all");
            elements.click(showAll);
        } else {
            Log.info("Selecting subcategory: " + subCategory.getDisplayName());
            Locator subLink = parentItem.locator(".dropdown-menu a").filter(
                    new Locator.FilterOptions().setHasText(
                            Pattern.compile("^\\s*" + escapeRegex(subCategory.getDisplayName()) + "\\s*\\(")));
            elements.click(subLink.first());
        }
    }

    public void navigateToCategory(CategoryName category) {
        navigateToCategory(category, null);
    }

    public String getAlertText() {
        Locator alert = getAlertLocator();
        elements.waitForVisible(alert);
        return elements.getText(alert).trim();
    }

    public String getSuccessAlertText() {
        Locator alert = getSuccessAlertLocator();
        elements.waitForVisible(alert);
        return elements.getText(alert).trim();
    }

    public String getDangerAlertText() {
        Locator alert = getDangerAlertLocator();
        elements.waitForVisible(alert);
        return elements.getText(alert).trim();
    }

    public void clickLinkInsideAlert(String linkText) {
        Locator link = getAlertLocator().getByRole(
                AriaRole.LINK, new Locator.GetByRoleOptions().setName(linkText));
        elements.click(link);
    }

    public void dismissAlertIfVisible() {
        Locator closeBtns = page.locator("#alert .btn-close, .alert.alert-dismissible .btn-close");
        while (closeBtns.count() > 0 && closeBtns.first().isVisible()) {
            elements.click(closeBtns.first());
        }
    }

    public void hoverCategoryDropdown(CategoryName parentCategory) {
        Locator parentLink = getTopCategoryLink(parentCategory);
        ensureCategoryDropdownOpen(parentLink.locator(".."), parentLink);
    }

    public Locator getCategoryDropdownMenuLocator(CategoryName parentCategory) {
        return getTopCategoryLink(parentCategory).locator("..").locator(".dropdown-menu");
    }

    // ==================================================
    // MINI-CART DROPDOWN
    // ==================================================

    public void openMiniCart() {
        Log.info("Opening header mini-cart dropdown");
        elements.click(HEADER_CART_BUTTON);
    }

    public Locator getMiniCartDropdownLocator() {
        return page.locator("#header-cart .dropdown-menu");
    }

    public int getMiniCartItemCount() {
        return page.locator("#header-cart .dropdown-menu table.table-striped tbody tr").count();
    }

    public void removeItemFromMiniCart(String productName) {
        Log.info("Removing item from mini-cart: " + productName);
        Locator row = page.locator("#header-cart .dropdown-menu table.table-striped tbody tr")
                .filter(new Locator.FilterOptions().setHasText(productName)).first();
        elements.click(row.locator("button[type='submit'][title='Remove']"));
    }

    public void clickMiniCartViewCart() {
        Log.info("Clicking View Cart inside mini-cart");
        elements.click(page.locator("#header-cart .dropdown-menu a[href*='route=checkout/cart']"));
    }

    public void clickMiniCartCheckout() {
        Log.info("Clicking Checkout inside mini-cart");
        elements.click(page.locator("#header-cart .dropdown-menu a[href*='route=checkout/checkout']"));
    }

    // ==================================================
    // FOOTER & BREADCRUMB
    // ==================================================

    public Locator getFooterLinkLocator(String linkText) {
        return page.locator("footer a").filter(
                new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(linkText) + "\\s*$")))
                .first();
    }

    public void clickFooterLink(String linkText) {
        Log.info("Clicking footer link: " + linkText);
        elements.click(getFooterLinkLocator(linkText));
    }

    public java.util.List<String> getBreadcrumbTexts() {
        return page.locator("ul.breadcrumb li").allInnerTexts();
    }

    public void clickBreadcrumbHome() {
        Log.info("Clicking Home icon in breadcrumb");
        elements.click(page.locator("ul.breadcrumb li").first().locator("a"));
    }
}
