package com.opencart.enums;

/**
 * Fixed OpenCart route fragments and expected titles/headings verified in the live application.
 */
public enum PageRoute {
    HOME("route=common/home", "Your Store"),
    REGISTER("route=account/register", "Register Account"),
    REGISTER_SUCCESS("route=account/success", "Your Account Has Been Created!"),
    LOGIN("route=account/login", "Account Login"),
    FORGOT_PASSWORD("route=account/forgotten", "Forgot Your Password?"),
    ACCOUNT("route=account/account", "My Account"),
    EDIT_ACCOUNT("route=account/edit", "My Account Information"),
    CHANGE_PASSWORD("route=account/password", "Change Password"),
    ADDRESS_BOOK("route=account/address", "Address Book"),
    ADDRESS_FORM("route=account/address.form", "Address Book"),
    ORDER_HISTORY("route=account/order", "Orders"),
    ORDER_INFO("route=account/order.info", "Order #"),
    NEWSLETTER("route=account/newsletter", "Newsletter Subscription"),
    DOWNLOADS("route=account/download", "Downloads"),
    REWARD_POINTS("route=account/reward", "Your Reward Points"),
    RETURNS("route=account/returns", "Product Returns"),
    TRANSACTIONS("route=account/transaction", "Your Transactions"),
    AFFILIATE("route=account/affiliate", "Your Affiliate Information"),
    LOGOUT("route=account/logout", "Account Logout"),
    SEARCH("route=product/search", "Search"),
    CATEGORY("route=product/category", "Category"),
    PRODUCT("route=product/product", "Product"),
    CART("route=checkout/cart", "Shopping Cart"),
    WISHLIST("route=account/wishlist", "My Wishlist"),
    COMPARE("route=product/compare", "Product Comparison"),
    CHECKOUT("route=checkout/checkout", "Checkout"),
    ORDER_SUCCESS("route=checkout/success", "Your order has been placed!"),
    CONTACT_US("route=information/contact", "Contact Us"),
    CONTACT_SUCCESS("route=information/contact.success", "Contact Us"),
    INFORMATION("route=information/information", "Information"),
    SITEMAP("route=information/sitemap", "Site Map"),
    BRANDS("route=product/manufacturer", "Find Your Favorite Brand"),
    SPECIALS("route=product/special", "Special Offers"),
    GIFT_CERTIFICATES("route=checkout/voucher", "Purchase a Gift Certificate");

    private final String routeParam;
    private final String expectedTitle;

    PageRoute(String routeParam, String expectedTitle) {
        this.routeParam = routeParam;
        this.expectedTitle = expectedTitle;
    }

    public String getRouteParam() {
        return routeParam;
    }

    public String getExpectedTitle() {
        return expectedTitle;
    }
}
