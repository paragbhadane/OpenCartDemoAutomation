package com.opencart.pages;

import java.util.List;
import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for the OpenCart Home Page (Featured products, banner, quick actions).
 */
public class HomePage extends BasePage {

    private final Locator FEATURED_HEADING;
    private final Locator FEATURED_PRODUCT_CARDS;
    private final Locator TOP_NAV_LINKS;

    public HomePage(Page page) {
        super(page);
        FEATURED_HEADING = page.locator("#content h3").filter(
                new Locator.FilterOptions().setHasText("Featured"));
        FEATURED_PRODUCT_CARDS = page.locator("#content .product-thumb");
        TOP_NAV_LINKS = page.locator("#narbar-menu ul.navbar-nav > li.nav-item > a.nav-link");
    }

    public Locator getFeaturedHeadingLocator() {
        return FEATURED_HEADING;
    }

    public Locator getFeaturedCardsLocator() {
        return FEATURED_PRODUCT_CARDS;
    }

    public int getFeaturedProductCount() {
        return elements.getCount(FEATURED_PRODUCT_CARDS);
    }

    public List<String> getFeaturedProductNames() {
        return FEATURED_PRODUCT_CARDS.locator(".description h4 a").allInnerTexts();
    }

    public List<String> getTopCategoryNames() {
        return TOP_NAV_LINKS.allInnerTexts();
    }

    public Locator getProductCard(String productName) {
        return FEATURED_PRODUCT_CARDS.filter(new Locator.FilterOptions().setHas(
                page.locator(".description h4 a").filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile("^\\s*" + escapeRegex(productName) + "\\s*$")))));
    }

    public String getFeaturedProductPrice(String productName) {
        Locator priceLocator = getProductCard(productName).first().locator(".price .price-new");
        return elements.getText(priceLocator).trim();
    }

    public void openFeaturedProduct(String productName) {
        Log.info("Opening featured product: " + productName);
        Locator titleLink = getProductCard(productName).first().locator(".description h4 a");
        elements.click(titleLink);
    }

    public void addFeaturedProductToCart(String productName) {
        Log.info("Clicking Add to Cart on featured card: " + productName);
        Locator btn = getProductCard(productName).first()
                .locator("button[formaction*='route=checkout/cart.add']");
        elements.click(btn);
    }

    public void addFeaturedProductToWishlist(String productName) {
        Log.info("Clicking Add to Wish List on featured card: " + productName);
        Locator btn = getProductCard(productName).first()
                .locator("button[formaction*='route=account/wishlist.add']");
        elements.click(btn);
    }

    public void addFeaturedProductToCompare(String productName) {
        Log.info("Clicking Compare this Product on featured card: " + productName);
        Locator btn = getProductCard(productName).first()
                .locator("button[formaction*='route=product/compare.add']");
        elements.click(btn);
    }

    // ==================================================
    // BANNERS & CAROUSELS
    // ==================================================

    public int getMainCarouselSlideCount() {
        return elements.getCount(page.locator("#carousel-banner-0 .carousel-item"));
    }

    public void clickMainCarouselIndicator(int index) {
        Log.info("Clicking hero carousel indicator index: " + index);
        elements.click(page.locator("#carousel-banner-0 .carousel-indicators button[data-bs-slide-to='" + index + "']"));
    }

    public Locator getMainCarouselSlideLocator(int index) {
        return page.locator("#carousel-banner-0 .carousel-item").nth(index);
    }

    public int getManufacturerCarouselSlideCount() {
        return elements.getCount(page.locator("#carousel-banner-1 .carousel-item"));
    }

    public void clickManufacturerCarouselNext() {
        Log.info("Clicking next arrow on manufacturer carousel");
        elements.click(page.locator("#carousel-banner-1 button.carousel-control-next"));
    }

    public Locator getManufacturerCarouselSlideLocator(int index) {
        return page.locator("#carousel-banner-1 .carousel-item").nth(index);
    }
}
