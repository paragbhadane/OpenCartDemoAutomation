package com.opencart.enums;

/**
 * Fixed sort options available on OpenCart search and category pages.
 */
public enum SortOption {
    DEFAULT("Default"),
    NAME_ASC("Name (A - Z)"),
    NAME_DESC("Name (Z - A)"),
    PRICE_ASC("Price (Low > High)"),
    PRICE_DESC("Price (High > Low)"),
    RATING_DESC("Rating (Highest)"),
    RATING_ASC("Rating (Lowest)"),
    MODEL_ASC("Model (A - Z)"),
    MODEL_DESC("Model (Z - A)");

    private final String visibleText;

    SortOption(String visibleText) {
        this.visibleText = visibleText;
    }

    public String getVisibleText() {
        return visibleText;
    }
}
