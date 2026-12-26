package com.opencart.base;

import com.microsoft.playwright.Page;
import com.opencart.models.TestContext;
import com.opencart.pages.AccountPage;
import com.opencart.pages.AddressBookPage;
import com.opencart.pages.CartPage;
import com.opencart.pages.CategoryPage;
import com.opencart.pages.ChangePasswordPage;
import com.opencart.pages.CheckoutPage;
import com.opencart.pages.CommonSection;
import com.opencart.pages.ComparePage;
import com.opencart.pages.ContactUsPage;
import com.opencart.pages.EditAccountPage;
import com.opencart.pages.ForgotPasswordPage;
import com.opencart.pages.HomePage;
import com.opencart.pages.InformationPage;
import com.opencart.pages.LoginPage;
import com.opencart.pages.NewsletterPage;
import com.opencart.pages.OrderHistoryPage;
import com.opencart.pages.ProductDetailsPage;
import com.opencart.pages.RegisterPage;
import com.opencart.pages.SearchResultsPage;
import com.opencart.pages.WishlistPage;

/**
 * Centralized Page Object and per-test State Context manager.
 * Ensures each test execution maintains isolated Page Objects and Cart/Wishlist maps.
 */
public class PageManager {

    public final TestContext context;
    public final CommonSection common;
    public final HomePage home;
    public final RegisterPage register;
    public final LoginPage login;
    public final ForgotPasswordPage forgotPassword;
    public final AccountPage account;
    public final EditAccountPage editAccount;
    public final ChangePasswordPage changePassword;
    public final AddressBookPage addressBook;
    public final OrderHistoryPage orderHistory;
    public final NewsletterPage newsletter;
    public final SearchResultsPage searchResults;
    public final CategoryPage category;
    public final ProductDetailsPage productDetails;
    public final CartPage cart;
    public final WishlistPage wishlist;
    public final ComparePage compare;
    public final CheckoutPage checkout;
    public final ContactUsPage contactUs;
    public final InformationPage information;

    public PageManager(Page page) {
        this.context = new TestContext();
        this.common = new CommonSection(page);
        this.home = new HomePage(page);
        this.register = new RegisterPage(page);
        this.login = new LoginPage(page);
        this.forgotPassword = new ForgotPasswordPage(page);
        this.account = new AccountPage(page);
        this.editAccount = new EditAccountPage(page);
        this.changePassword = new ChangePasswordPage(page);
        this.addressBook = new AddressBookPage(page);
        this.orderHistory = new OrderHistoryPage(page);
        this.newsletter = new NewsletterPage(page);
        this.searchResults = new SearchResultsPage(page);
        this.category = new CategoryPage(page);
        this.productDetails = new ProductDetailsPage(page);
        this.cart = new CartPage(page);
        this.wishlist = new WishlistPage(page);
        this.compare = new ComparePage(page);
        this.checkout = new CheckoutPage(page);
        this.contactUs = new ContactUsPage(page);
        this.information = new InformationPage(page);
    }
}
