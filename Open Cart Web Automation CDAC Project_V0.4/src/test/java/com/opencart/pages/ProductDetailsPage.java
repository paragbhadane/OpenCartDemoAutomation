package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for the OpenCart 4.x Product Details Page.
 * Scopes Wishlist/Compare action buttons to the main product container to avoid
 * ambiguity with Related Products cards on the same page.
 */
public class ProductDetailsPage extends BasePage {

    private final Locator PRODUCT_TITLE;
    private final Locator PRODUCT_METADATA_LIST;
    private final Locator PRODUCT_PRICE;
    private final Locator QUANTITY_INPUT;
    private final Locator ADD_TO_CART_BUTTON;
    private final Locator ADD_TO_WISHLIST_BUTTON;
    private final Locator COMPARE_PRODUCT_BUTTON;
    private final Locator DESCRIPTION_TAB;
    private final Locator SPECIFICATION_TAB;
    private final Locator REVIEW_TAB;
    private final Locator DESCRIPTION_CONTENT;
    private final Locator SPECIFICATION_CONTENT;
    private final Locator REVIEW_CONTENT;

    public ProductDetailsPage(Page page) {
        super(page);
        PRODUCT_TITLE = page.locator("#content h1");
        PRODUCT_METADATA_LIST = page.locator("#content > .row .col-sm ul.list-unstyled").first();
        PRODUCT_PRICE = page.locator("#content > .row .col-sm span.price-new").first();
        QUANTITY_INPUT = page.locator("#input-quantity");
        ADD_TO_CART_BUTTON = page.locator("#button-cart");
        ADD_TO_WISHLIST_BUTTON = page.locator(
                "#content > .row button[formaction*='route=account/wishlist.add']").first();
        COMPARE_PRODUCT_BUTTON = page.locator(
                "#content > .row button[formaction*='route=product/compare.add']").first();
        DESCRIPTION_TAB = page.locator("ul.nav.nav-tabs a[href='#tab-description']");
        SPECIFICATION_TAB = page.locator("ul.nav.nav-tabs a[href='#tab-specification']");
        REVIEW_TAB = page.locator("ul.nav.nav-tabs a[href='#tab-review']");
        DESCRIPTION_CONTENT = page.locator("#tab-description");
        SPECIFICATION_CONTENT = page.locator("#tab-specification");
        REVIEW_CONTENT = page.locator("#tab-review");
    }

    public Locator getProductTitleLocator() {
        return PRODUCT_TITLE;
    }

    public Locator getPriceLocator() {
        return PRODUCT_PRICE;
    }

    public Locator getMetadataListLocator() {
        return PRODUCT_METADATA_LIST;
    }

    public Locator getDescriptionContentLocator() {
        return DESCRIPTION_CONTENT;
    }

    public Locator getSpecificationContentLocator() {
        return SPECIFICATION_CONTENT;
    }

    public Locator getReviewContentLocator() {
        return REVIEW_CONTENT;
    }

    public String getProductTitle() {
        return elements.getText(PRODUCT_TITLE).trim();
    }

    public String getUnitPrice() {
        return elements.getText(PRODUCT_PRICE).trim();
    }

    public String getMetadataText() {
        return elements.getText(PRODUCT_METADATA_LIST).trim();
    }

    public void setQuantity(int quantity) {
        Log.info("Setting product quantity to: " + quantity);
        elements.enterText(QUANTITY_INPUT, String.valueOf(quantity));
    }

    public String getQuantity() {
        return elements.getValue(QUANTITY_INPUT).trim();
    }

    public void clickAddToCart() {
        Log.info("Clicking Add to Cart on Product Details page");
        elements.click(ADD_TO_CART_BUTTON);
    }

    public void addToCartWithQuantity(int quantity) {
        setQuantity(quantity);
        clickAddToCart();
    }

    public void clickAddToWishlist() {
        Log.info("Clicking Add to Wish List on Product Details page");
        elements.click(ADD_TO_WISHLIST_BUTTON);
    }

    public void clickCompareThisProduct() {
        Log.info("Clicking Compare this Product on Product Details page");
        elements.click(COMPARE_PRODUCT_BUTTON);
    }

    public void openDescriptionTab() {
        Log.info("Opening Description tab");
        elements.click(DESCRIPTION_TAB);
    }

    public void openSpecificationTab() {
        Log.info("Opening Specification tab");
        elements.click(SPECIFICATION_TAB);
    }

    public boolean hasSpecificationTab() {
        return elements.getCount(SPECIFICATION_TAB) > 0;
    }

    public void openReviewTab() {
        Log.info("Opening Reviews tab");
        elements.click(REVIEW_TAB);
    }

    // ==================================================
    // IMAGE GALLERY (MAGNIFIC POPUP)
    // ==================================================

    public void openMainImageGallery() {
        Log.info("Opening product image gallery lightbox");
        elements.click(page.locator(".magnific-popup > a").first());
    }

    public Locator getGalleryModalLocator() {
        return page.locator(".mfp-wrap");
    }

    public Locator getGalleryCounterLocator() {
        return page.locator(".mfp-counter");
    }

    public void clickNextGalleryImage() {
        Log.info("Advancing to next gallery image");
        elements.click(page.locator("button.mfp-arrow-right"));
    }

    public void closeImageGallery() {
        Log.info("Closing image gallery lightbox");
        elements.click(page.locator("button.mfp-close"));
    }

    // ==================================================
    // RELATED PRODUCTS & OPTIONS & REVIEWS
    // ==================================================

    public Locator getRelatedProductCardsLocator() {
        return page.locator("#content .product-thumb");
    }

    public Locator getReviewNameInputLocator() {
        return page.locator("#form-review #input-name");
    }

    public Locator getReviewTextInputLocator() {
        return page.locator("#form-review #input-text");
    }

    public Locator getReviewRatingInputsLocator() {
        return page.locator("#form-review #input-rating input[type='radio']");
    }

    public Locator getReviewSubmitButtonLocator() {
        return page.locator("#form-review #button-review");
    }

    public void enterQuantityText(String rawQuantity) {
        Log.info("Entering raw quantity: " + rawQuantity);
        elements.enterText(QUANTITY_INPUT, rawQuantity);
    }

    public void selectRadioOptionById(String valueId) {
        elements.selectRadio(page.locator("#input-option-value-" + valueId));
    }

    public void checkCheckboxOptionById(String valueId) {
        elements.check(page.locator("#input-option-value-" + valueId));
    }

    public void enterTextOption(String optionId, String value) {
        elements.enterText(page.locator("#input-option-" + optionId), value);
    }

    public void selectDropdownOption(String optionId, String value) {
        elements.selectByValue(page.locator("#input-option-" + optionId), value);
    }

    public Locator getOptionErrorLocator(String optionId) {
        return page.locator("#error-option-" + optionId);
    }

    public Locator getMinimumQuantityNoticeLocator() {
        return page.locator("#product .alert-info");
    }
}
