package com.opencart.models;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import com.opencart.exceptions.FrameworkException;

/**
 * Represents an item tracked across Product Details, Cart, Wishlist, and Checkout.
 * Stores product name, quantity, unit price, and total price with normalized
 * BigDecimal parsing and Map conversion helpers.
 */
public class ProductItem {

    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;

    public ProductItem() {
        this.quantity = 1;
        this.unitPrice = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.totalPrice = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public ProductItem(String productName, int quantity, String rawUnitPrice) {
        setProductName(productName);
        setQuantity(quantity);
        setUnitPrice(rawUnitPrice);
        recalculateTotal();
    }

    public ProductItem(String productName, int quantity, BigDecimal unitPrice, BigDecimal totalPrice) {
        setProductName(productName);
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        setTotalPrice(totalPrice);
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new FrameworkException("Product name must not be blank");
        }
        this.productName = productName.trim();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new FrameworkException("Product quantity cannot be negative: " + quantity);
        }
        this.quantity = quantity;
        recalculateTotal();
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice must not be null")
                .setScale(2, RoundingMode.HALF_UP);
        recalculateTotal();
    }

    public void setUnitPrice(String rawUnitPrice) {
        setUnitPrice(parsePrice(rawUnitPrice));
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = Objects.requireNonNull(totalPrice, "totalPrice must not be null")
                .setScale(2, RoundingMode.HALF_UP);
    }

    public void setTotalPrice(String rawTotalPrice) {
        setTotalPrice(parsePrice(rawTotalPrice));
    }

    public String getFormattedUnitPrice() {
        return "$" + unitPrice.toPlainString();
    }

    public String getFormattedTotalPrice() {
        return "$" + totalPrice.toPlainString();
    }

    /**
     * Converts this product record into a Map containing name, quantity, and prices.
     */
    public Map<String, String> toMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("productName", productName);
        map.put("quantity", String.valueOf(quantity));
        map.put("unitPrice", getFormattedUnitPrice());
        map.put("totalPrice", getFormattedTotalPrice());
        return map;
    }

    /**
     * Converts this product record into a Map of core fields (name, quantity, unitPrice).
     */
    public Map<String, String> toBasicMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("productName", productName);
        map.put("quantity", String.valueOf(quantity));
        map.put("unitPrice", getFormattedUnitPrice());
        return map;
    }

    /**
     * Converts this product record into a Map matching Checkout Order Summary (name, quantity, totalPrice).
     */
    public Map<String, String> toCheckoutSummaryMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("productName", productName);
        map.put("quantity", String.valueOf(quantity));
        map.put("totalPrice", getFormattedTotalPrice());
        return map;
    }

    private void recalculateTotal() {
        if (unitPrice != null) {
            this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity))
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    /**
     * Parses a formatted price string such as "$602.00" or "$1,202.00" into BigDecimal.
     */
    public static BigDecimal parsePrice(String rawPrice) {
        if (rawPrice == null || rawPrice.isBlank()) {
            throw new FrameworkException("Price text must not be blank");
        }
        String cleaned = rawPrice.replaceAll("[^0-9.-]", "");
        if (cleaned.isEmpty()) {
            throw new FrameworkException("Unable to parse price from text: '" + rawPrice + "'");
        }
        try {
            return new BigDecimal(cleaned).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new FrameworkException("Invalid numeric price: '" + rawPrice + "'", e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductItem other)) return false;
        return quantity == other.quantity
                && Objects.equals(productName, other.productName)
                && Objects.equals(unitPrice, other.unitPrice)
                && Objects.equals(totalPrice, other.totalPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productName, quantity, unitPrice, totalPrice);
    }

    @Override
    public String toString() {
        return "ProductItem{name='" + productName + "', qty=" + quantity
                + ", unitPrice=" + unitPrice + ", totalPrice=" + totalPrice + "}";
    }
}
