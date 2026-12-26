package com.opencart.enums;

/**
 * Fixed store currency options in OpenCart.
 */
public enum CurrencyType {
    EUR("EUR", "€ Euro"),
    GBP("GBP", "£ Pound Sterling"),
    USD("USD", "$ US Dollar");

    private final String code;
    private final String displayLabel;

    CurrencyType(String code, String displayLabel) {
        this.code = code;
        this.displayLabel = displayLabel;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }
}
