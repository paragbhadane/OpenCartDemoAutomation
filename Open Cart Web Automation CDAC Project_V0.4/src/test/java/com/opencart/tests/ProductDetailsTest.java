package com.opencart.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Map;
import java.util.regex.Pattern;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.dataProvider.TestDataProvider;
import com.opencart.enums.AlertMessage;
import com.opencart.enums.PageRoute;

/**
 * Module 7: Product Details metadata, gallery lightbox, related products,
 * required/optional options, invalid quantities, and review tab UI coverage.
 */
public class ProductDetailsTest extends BaseTest {

    @Test(dataProvider = "productCartData", dataProviderClass = TestDataProvider.class,
            groups = { "smoke", "sanity", "regression", "functional", "positive", "crossbrowser" })
    public void verifyProductMetadataAndTabs(Map<String, String> row) {
        String productName = row.get("productName");

        pages.common.searchProduct(productName);
        pages.searchResults.openProduct(productName);

        assertThat(page).hasURL(Pattern.compile(PageRoute.PRODUCT.getRouteParam()));
        assertThat(pages.productDetails.getProductTitleLocator()).hasText(productName);
        assertThat(pages.productDetails.getPriceLocator()).hasText(row.get("expectedPrice"));

        String metadata = pages.productDetails.getMetadataText();
        String expectedBrand = row.get("expectedBrand");
        String expectedCode = row.get("expectedCode");
        String expectedAvailability = row.get("expectedAvailability");

        if (expectedBrand != null && !expectedBrand.isEmpty()) {
            Assert.assertTrue(metadata.contains(expectedBrand));
        }
        if (expectedCode != null && !expectedCode.isEmpty()) {
            Assert.assertTrue(metadata.contains(expectedCode));
        }
        if (expectedAvailability != null && !expectedAvailability.isEmpty()) {
            Assert.assertTrue(metadata.contains(expectedAvailability));
        }

        if (pages.productDetails.hasSpecificationTab()) {
            pages.productDetails.openSpecificationTab();
            assertThat(pages.productDetails.getSpecificationContentLocator()).isVisible();
        }
        pages.productDetails.openReviewTab();
        assertThat(pages.productDetails.getReviewContentLocator()).isVisible();
        pages.productDetails.openDescriptionTab();
        assertThat(pages.productDetails.getDescriptionContentLocator()).isVisible();
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyImageGalleryLightbox() {
        pages.home.openFeaturedProduct("MacBook");
        pages.productDetails.openMainImageGallery();

        assertThat(pages.productDetails.getGalleryModalLocator()).isVisible();
        assertThat(pages.productDetails.getGalleryCounterLocator()).hasText("1 of 5");

        pages.productDetails.clickNextGalleryImage();
        assertThat(pages.productDetails.getGalleryCounterLocator()).hasText("2 of 5");

        pages.productDetails.closeImageGallery();
        assertThat(pages.productDetails.getGalleryModalLocator()).isHidden();
    }

    @Test(groups = { "regression", "functional", "positive" })
    public void verifyRelatedProductsDisplayed() {
        pages.home.openFeaturedProduct("Apple Cinema 30\"");
        Assert.assertTrue(pages.productDetails.getRelatedProductCardsLocator().count() > 0,
                "Apple Cinema 30\" should display related products");
    }

    @Test(groups = { "regression", "functional", "negative", "boundary" })
    public void verifyConfigurableProductOptionsAndValidation() {
        pages.home.openFeaturedProduct("Apple Cinema 30\"");
        assertThat(pages.productDetails.getMinimumQuantityNoticeLocator())
                .containsText("minimum quantity of 2");

        // Select radio, checkbox, text, dropdown option while omitting required file upload (222)
        pages.productDetails.selectRadioOptionById("5");
        pages.productDetails.checkCheckboxOptionById("8");
        pages.productDetails.enterTextOption("208", "Custom QA Text");
        pages.productDetails.selectDropdownOption("217", "4");

        pages.productDetails.clickAddToCart();
        assertThat(pages.productDetails.getOptionErrorLocator("222")).isVisible();
        assertThat(pages.common.getHeaderCartButtonLocator()).containsText("0 item(s)");
    }

    @Test(groups = { "smoke", "regression", "functional", "negative", "critical" })
    public void verifyMissingRequiredOptionError() {
        pages.home.openFeaturedProduct("Canon EOS 5D");
        pages.productDetails.clickAddToCart();

        assertThat(pages.productDetails.getOptionErrorLocator("226")).isVisible();
        assertThat(pages.common.getHeaderCartButtonLocator()).containsText("0 item(s)");
    }

    @Test(groups = { "regression", "functional", "boundary", "negative" })
    public void verifyInvalidQuantityInputs() {
        String[] invalidQuantities = { "0", "-2", "abc" };
        for (String qty : invalidQuantities) {
            pages.common.clickLogo();
            pages.home.openFeaturedProduct("MacBook");
            pages.productDetails.enterQuantityText(qty);
            pages.productDetails.clickAddToCart();

            // OpenCart rejects or clamps non-positive/non-numeric quantities without adding invalid rows
            assertThat(pages.common.getHeaderCartButtonLocator()).containsText("0 item(s)");
        }
    }

    @Test(groups = { "regression", "functional" })
    public void verifyReviewTabControlsPresent() {
        // Note: Submitting POST product/review.write hits a backend PHP loader error in this OC4 instance
        pages.home.openFeaturedProduct("MacBook");
        pages.productDetails.openReviewTab();

        assertThat(pages.productDetails.getReviewNameInputLocator()).isVisible();
        assertThat(pages.productDetails.getReviewTextInputLocator()).isVisible();
        Assert.assertEquals(pages.productDetails.getReviewRatingInputsLocator().count(), 5);
        assertThat(pages.productDetails.getReviewSubmitButtonLocator()).isVisible();
    }
}
