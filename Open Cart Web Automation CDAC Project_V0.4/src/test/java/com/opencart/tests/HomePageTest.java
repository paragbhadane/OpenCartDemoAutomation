package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.List;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.enums.CategoryName;
import com.opencart.enums.CurrencyType;
import com.opencart.enums.PageRoute;

/**
 * Module 1: Home Page verification tests covering loading, title/logo, header/footer links,
 * category menus/subcategories, featured products, carousels, currency switching, and logo return.
 */
public class HomePageTest extends BaseTest {

    @Test(groups = { "smoke", "sanity", "regression", "functional", "positive", "critical", "crossbrowser" })
    public void verifyHomePageLoadsWithTitleLogoAndHeader() {
        assertThat(page).hasTitle(PageRoute.HOME.getExpectedTitle());
        assertThat(pages.common.getLogoImageLocator()).isVisible();
        assertThat(pages.common.getSearchInputLocator()).isVisible();
        assertThat(pages.common.getHeaderCartButtonLocator()).containsText("0 item(s) - $0.00");
        assertThat(pages.common.getWishlistLinkLocator()).containsText("Wish List (0)");
    }

    @Test(groups = { "smoke", "regression", "functional", "positive", "crossbrowser" })
    public void verifyCategoryMenuAndSubcategories() {
        List<String> navCategories = pages.home.getTopCategoryNames();
        Assert.assertTrue(navCategories.contains(CategoryName.DESKTOPS.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.LAPTOPS_AND_NOTEBOOKS.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.COMPONENTS.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.TABLETS.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.SOFTWARE.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.PHONES_AND_PDAS.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.CAMERAS.getDisplayName()));
        Assert.assertTrue(navCategories.contains(CategoryName.MP3_PLAYERS.getDisplayName()));

        pages.common.hoverCategoryDropdown(CategoryName.DESKTOPS);
        var desktopMenu = pages.common.getCategoryDropdownMenuLocator(CategoryName.DESKTOPS);
        assertThat(desktopMenu).isVisible();
        assertThat(desktopMenu).containsText("PC");
        assertThat(desktopMenu).containsText("Mac");
        assertThat(desktopMenu).containsText("Show All Desktops");
    }

    @Test(groups = { "smoke", "regression", "functional", "positive" })
    public void verifyFeaturedProductsDisplayed() {
        assertThat(pages.home.getFeaturedHeadingLocator()).isVisible();
        assertThat(pages.home.getFeaturedCardsLocator()).hasCount(4);

        List<String> featuredNames = pages.home.getFeaturedProductNames();
        Assert.assertTrue(featuredNames.contains("MacBook"));
        Assert.assertTrue(featuredNames.contains("iPhone"));
        Assert.assertTrue(featuredNames.contains("Apple Cinema 30\""));
        Assert.assertTrue(featuredNames.contains("Canon EOS 5D"));
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyPromotionalBannersAndCarousels() {
        Assert.assertEquals(pages.home.getMainCarouselSlideCount(), 2,
                "Hero banner carousel should contain 2 slides");
        pages.home.clickMainCarouselIndicator(1);
        assertThat(pages.home.getMainCarouselSlideLocator(1)).hasClass(Pattern.compile("active"));

        Assert.assertEquals(pages.home.getManufacturerCarouselSlideCount(), 3,
                "Manufacturer logo carousel should contain 3 slides");
        pages.home.clickManufacturerCarouselNext();
        assertThat(pages.home.getManufacturerCarouselSlideLocator(1)).isAttached();
    }

    @Test(groups = { "sanity", "regression", "functional", "positive" })
    public void verifyCurrencySwitchingUpdatesPrices() {
        pages.common.selectCurrency(CurrencyType.EUR);
        Assert.assertTrue(pages.common.getActiveCurrencyText().contains("€"));
        Assert.assertTrue(pages.home.getFeaturedProductPrice("MacBook").contains("@"));

        pages.common.selectCurrency(CurrencyType.GBP);
        Assert.assertTrue(pages.common.getActiveCurrencyText().contains("£"));
        Assert.assertTrue(pages.home.getFeaturedProductPrice("MacBook").contains("@"));

        pages.common.selectCurrency(CurrencyType.USD);
        Assert.assertTrue(pages.common.getActiveCurrencyText().contains("$"));
        Assert.assertTrue(pages.home.getFeaturedProductPrice("MacBook").contains("@"));
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyHeaderFooterNavigationAndReturnHome() {
        assertThat(pages.common.getFooterLinkLocator("About Us")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Privacy Policy")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Terms & Conditions")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Delivery Information")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Contact Us")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Site Map")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Brands")).isVisible();
        assertThat(pages.common.getFooterLinkLocator("Specials")).isVisible();

        pages.common.clickLogin();
        assertThat(page).hasURL(Pattern.compile(PageRoute.LOGIN.getRouteParam()));

        pages.common.clickLogo();
        assertThat(page).hasTitle(PageRoute.HOME.getExpectedTitle());
    }
}
