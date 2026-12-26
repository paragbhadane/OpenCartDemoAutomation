package com.opencart.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.opencart.base.BasePage;
import com.opencart.utils.Log;

/**
 * Page Object for OpenCart My Account Dashboard, Account Logout,
 * and secondary account read-only subpages (Downloads, Reward Points, Returns, Transactions).
 */
public class AccountPage extends BasePage {

    private final Locator MY_ACCOUNT_HEADING;
    private final Locator LOGOUT_HEADING;
    private final Locator LOGOUT_CONTINUE_BUTTON;
    private final Locator SUBPAGE_HEADING;
    private final Locator SUBPAGE_BODY_TEXT;

    private final Locator EDIT_ACCOUNT_LINK;
    private final Locator CHANGE_PASSWORD_LINK;
    private final Locator ADDRESS_BOOK_LINK;
    private final Locator MODIFY_WISHLIST_LINK;
    private final Locator ORDER_HISTORY_LINK;
    private final Locator DOWNLOADS_LINK;
    private final Locator REWARD_POINTS_LINK;
    private final Locator RETURNS_LINK;
    private final Locator TRANSACTIONS_LINK;
    private final Locator NEWSLETTER_LINK;

    public AccountPage(Page page) {
        super(page);
        MY_ACCOUNT_HEADING = page.locator("#content h2").filter(
                new Locator.FilterOptions().setHasText("My Account"));
        LOGOUT_HEADING = page.locator("#content h1");
        LOGOUT_CONTINUE_BUTTON = page.locator("#content a.btn.btn-primary");
        SUBPAGE_HEADING = page.locator("#content h1");
        SUBPAGE_BODY_TEXT = page.locator("#content");

        EDIT_ACCOUNT_LINK = page.locator("#content a[href*='route=account/edit']");
        CHANGE_PASSWORD_LINK = page.locator("#content a[href*='route=account/password']");
        ADDRESS_BOOK_LINK = page.locator("#content a[href*='route=account/address']");
        MODIFY_WISHLIST_LINK = page.locator("#content a[href*='route=account/wishlist']");
        ORDER_HISTORY_LINK = page.locator("#content a[href*='route=account/order']");
        DOWNLOADS_LINK = page.locator("#content a[href*='route=account/download']");
        REWARD_POINTS_LINK = page.locator("#content a[href*='route=account/reward']");
        RETURNS_LINK = page.locator("#content a[href*='route=account/returns']");
        TRANSACTIONS_LINK = page.locator("#content a[href*='route=account/transaction']");
        NEWSLETTER_LINK = page.locator("#content a[href*='route=account/newsletter']");
    }

    public Locator getMyAccountHeadingLocator() {
        return MY_ACCOUNT_HEADING;
    }

    public Locator getLogoutHeadingLocator() {
        return LOGOUT_HEADING;
    }

    public Locator getSubpageHeadingLocator() {
        return SUBPAGE_HEADING;
    }

    public Locator getSubpageContentLocator() {
        return SUBPAGE_BODY_TEXT;
    }

    public Locator getEditAccountLinkLocator() {
        return EDIT_ACCOUNT_LINK;
    }

    public Locator getChangePasswordLinkLocator() {
        return CHANGE_PASSWORD_LINK;
    }

    public Locator getAddressBookLinkLocator() {
        return ADDRESS_BOOK_LINK;
    }

    public Locator getOrderHistoryLinkLocator() {
        return ORDER_HISTORY_LINK;
    }

    public Locator getNewsletterLinkLocator() {
        return NEWSLETTER_LINK;
    }

    public void clickEditAccount() {
        Log.info("Navigating to Edit Account Information");
        elements.click(EDIT_ACCOUNT_LINK);
    }

    public void clickChangePassword() {
        Log.info("Navigating to Change Password");
        elements.click(CHANGE_PASSWORD_LINK);
    }

    public void clickAddressBook() {
        Log.info("Navigating to Address Book");
        elements.click(ADDRESS_BOOK_LINK);
    }

    public void clickModifyWishlist() {
        Log.info("Clicking Modify your wish list link");
        elements.click(MODIFY_WISHLIST_LINK);
    }

    public void clickOrderHistory() {
        Log.info("Navigating to Order History");
        elements.click(ORDER_HISTORY_LINK);
    }

    public void clickDownloads() {
        Log.info("Navigating to Downloads");
        elements.click(DOWNLOADS_LINK);
    }

    public void clickRewardPoints() {
        Log.info("Navigating to Your Reward Points");
        elements.click(REWARD_POINTS_LINK);
    }

    public void clickReturns() {
        Log.info("Navigating to Product Returns");
        elements.click(RETURNS_LINK);
    }

    public void clickTransactions() {
        Log.info("Navigating to Your Transactions");
        elements.click(TRANSACTIONS_LINK);
    }

    public void clickNewsletter() {
        Log.info("Navigating to Newsletter Subscription");
        elements.click(NEWSLETTER_LINK);
    }

    public void clickLogoutContinue() {
        Log.info("Clicking Continue on Account Logout page");
        elements.click(LOGOUT_CONTINUE_BUTTON);
    }
}
