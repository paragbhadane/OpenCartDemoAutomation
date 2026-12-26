package com.opencart.enums;

/**
 * Fixed menu items under the OpenCart top-bar "My Account" dropdown.
 */
public enum AccountMenuOption {
    REGISTER("Register"),
    LOGIN("Login"),
    MY_ACCOUNT("My Account"),
    ORDER_HISTORY("Order History"),
    TRANSACTIONS("Transactions"),
    DOWNLOADS("Downloads"),
    LOGOUT("Logout");

    private final String label;

    AccountMenuOption(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
