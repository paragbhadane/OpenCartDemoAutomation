package com.opencart.enums;

/**
 * Fixed alert, validation, and empty-state messages verified in OpenCart 4.x.
 */
public enum AlertMessage {
    INVALID_LOGIN("Warning: No match for E-Mail Address and/or Password."),
    PRIVACY_POLICY_REQUIRED("Warning: You must agree to the Privacy Policy!"),
    DUPLICATE_EMAIL("Warning: E-Mail Address is already registered!"),
    FIRSTNAME_ERROR("First Name must be between 1 and 32 characters!"),
    LASTNAME_ERROR("Last Name must be between 1 and 32 characters!"),
    EMAIL_ERROR("E-Mail Address does not appear to be valid!"),
    PASSWORD_ERROR("Password must be between 4 and 20 characters!"),
    PASSWORD_CONFIRM_MISMATCH("Password confirmation does not match password!"),
    FORGOT_PASSWORD_NOT_FOUND("Warning: The E-Mail Address was not found in our records!"),
    FORGOT_PASSWORD_SUCCESS("Success: Your password has been successfully updated."),
    EMPTY_SEARCH("There is no product that matches the search criteria."),
    EMPTY_CATEGORY("There are no products to list in this category."),
    EMPTY_CART("Your shopping cart is empty!"),
    EMPTY_WISHLIST("Your wish list is empty."),
    EMPTY_COMPARE("You have not chosen any products to compare."),
    CART_ADDED_PREFIX("Success: You have added"),
    CART_MODIFIED("Success: You have modified your shopping cart!"),
    STOCK_UNAVAILABLE("Products marked with *** are not available in the desired quantity or not in stock!"),
    COUPON_REMOVED("Success: Your coupon discount has been removed!"),
    COUPON_INVALID("Warning: Coupon is either invalid, expired or reached its usage limit!"),
    VOUCHER_REMOVED("Success: Your gift certificate discount has been removed!"),
    VOUCHER_INVALID("Warning: Gift Certificate is either invalid or the balance has been used up!"),
    WISHLIST_ADDED_PREFIX("Success: You have added"),
    WISHLIST_LOGIN_REQUIRED("You must login or create an account to save"),
    COMPARE_ADDED_PREFIX("Success: You have added"),
    GUEST_SAVED("Success: Your guest account information has been saved!"),
    SHIPPING_ADDRESS_SAVED("Success: You have changed shipping address!"),
    SHIPPING_METHOD_SAVED("Success: You have changed shipping method!"),
    PAYMENT_METHOD_SAVED("Success: You have changed payment method!"),
    ACCOUNT_UPDATED("Success: Your account has been successfully updated."),
    PASSWORD_UPDATED("Success: Your password has been successfully updated."),
    ADDRESS_EMPTY("You have no addresses in your account."),
    ADDRESS_1_ERROR("Address must be between 3 and 128 characters!"),
    CITY_ERROR("City must be between 2 and 128 characters!"),
    POSTCODE_ERROR("Postcode must be between 2 and 10 characters!"),
    ZONE_ERROR("Please select a region / state!"),
    ADDRESS_ADDED("Your address has been successfully added"),
    ADDRESS_UPDATED("Your address has been successfully updated"),
    ADDRESS_DELETED("Your address has been successfully deleted"),
    ADDRESS_MIN_ONE("Warning: You must have at least one address!"),
    ADDRESS_DEFAULT_REQUIRED("Warning: Default address required!"),
    NEWSLETTER_UPDATED("Success: Your newsletter subscription has been successfully updated!"),
    ORDERS_EMPTY("You have not made any previous orders!"),
    DOWNLOADS_EMPTY("You have not made any previous downloadable orders!"),
    REWARDS_EMPTY("You do not have any reward points!"),
    TRANSACTIONS_EMPTY("You do not have any transactions!"),
    RETURNS_EMPTY("You have not made any previous returns!"),
    CONTACT_NAME_ERROR("Name must be between 3 and 32 characters!"),
    CONTACT_EMAIL_ERROR("E-Mail Address does not appear to be valid!"),
    CONTACT_ENQUIRY_ERROR("Enquiry must be between 10 and 3000 characters!"),
    CONTACT_SUCCESS("Your enquiry has been successfully sent to the store owner!");

    private final String text;

    AlertMessage(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}
