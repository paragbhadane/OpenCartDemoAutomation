package com.opencart.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Per-test state container maintaining Cart and Wishlist product maps and map lists.
 * Uses LinkedHashMap to preserve insertion order so tests can assert exact product name,
 * quantity, and price consistency across Product Details, Cart, Wishlist, and Checkout.
 */
public class TestContext {

    private Map<String, ProductItem> cartMap = new LinkedHashMap<>();
    private Map<String, ProductItem> wishlistMap = new LinkedHashMap<>();

    // ==================================================
    // CART MAP & MAP LIST (Getters, Setters & Mutators)
    // ==================================================

    public Map<String, ProductItem> getCartMap() {
        return Collections.unmodifiableMap(cartMap);
    }

    public void setCartMap(Map<String, ProductItem> cartMap) {
        Objects.requireNonNull(cartMap, "cartMap must not be null");
        this.cartMap = new LinkedHashMap<>(cartMap);
    }

    /**
     * Returns the stored cart items as a list of key-value maps
     * (productName, quantity, unitPrice, totalPrice).
     */
    public List<Map<String, String>> getCartMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : cartMap.values()) {
            list.add(item.toMap());
        }
        return list;
    }

    /**
     * Returns stored cart items with core fields (productName, quantity, unitPrice).
     */
    public List<Map<String, String>> getCartBasicMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : cartMap.values()) {
            list.add(item.toBasicMap());
        }
        return list;
    }

    /**
     * Returns stored cart items with Checkout summary fields (productName, quantity, totalPrice).
     */
    public List<Map<String, String>> getCartCheckoutMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : cartMap.values()) {
            list.add(item.toCheckoutSummaryMap());
        }
        return list;
    }

    /**
     * Updates the stored line total from the Shopping Cart page (reflecting OpenCart Eco Tax rules).
     */
    public void syncCartItemTotal(String productName, BigDecimal cartTotalPrice) {
        ProductItem existing = cartMap.get(productName);
        if (existing != null) {
            existing.setTotalPrice(cartTotalPrice);
        }
    }

    public void setCartMapList(List<Map<String, String>> items) {
        Objects.requireNonNull(items, "cartMapList must not be null");
        Map<String, ProductItem> updated = new LinkedHashMap<>();
        for (Map<String, String> row : items) {
            String name = row.get("productName");
            int qty = Integer.parseInt(row.getOrDefault("quantity", "1"));
            String price = row.get("unitPrice");
            updated.put(name, new ProductItem(name, qty, price));
        }
        this.cartMap = updated;
    }

    /**
     * Adds a product to the tracked Cart map or increments its quantity if already present.
     */
    public void addOrUpdateCartItem(String productName, int quantity, String unitPrice) {
        ProductItem existing = cartMap.get(productName);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            existing.setUnitPrice(unitPrice);
        } else {
            cartMap.put(productName, new ProductItem(productName, quantity, unitPrice));
        }
    }

    public void updateCartItemQuantity(String productName, int newQuantity) {
        if (newQuantity <= 0) {
            cartMap.remove(productName);
            return;
        }
        ProductItem existing = cartMap.get(productName);
        if (existing != null) {
            existing.setQuantity(newQuantity);
        }
    }

    public void removeCartItem(String productName) {
        cartMap.remove(productName);
    }

    public void clearCart() {
        cartMap.clear();
    }

    public BigDecimal getExpectedCartSubTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (ProductItem item : cartMap.values()) {
            sum = sum.add(item.getTotalPrice());
        }
        return sum;
    }

    // ==================================================
    // WISHLIST MAP & MAP LIST (Getters, Setters & Mutators)
    // ==================================================

    public Map<String, ProductItem> getWishlistMap() {
        return Collections.unmodifiableMap(wishlistMap);
    }

    public void setWishlistMap(Map<String, ProductItem> wishlistMap) {
        Objects.requireNonNull(wishlistMap, "wishlistMap must not be null");
        this.wishlistMap = new LinkedHashMap<>(wishlistMap);
    }

    /**
     * Returns the stored wishlist items as a list of key-value maps
     * (productName, quantity, unitPrice, totalPrice).
     */
    public List<Map<String, String>> getWishlistMapList() {
        List<Map<String, String>> list = new ArrayList<>();
        for (ProductItem item : wishlistMap.values()) {
            list.add(item.toMap());
        }
        return list;
    }

    public void setWishlistMapList(List<Map<String, String>> items) {
        Objects.requireNonNull(items, "wishlistMapList must not be null");
        Map<String, ProductItem> updated = new LinkedHashMap<>();
        for (Map<String, String> row : items) {
            String name = row.get("productName");
            int qty = Integer.parseInt(row.getOrDefault("quantity", "1"));
            String price = row.get("unitPrice");
            updated.put(name, new ProductItem(name, qty, price));
        }
        this.wishlistMap = updated;
    }

    public void addWishlistItem(String productName, String unitPrice) {
        wishlistMap.put(productName, new ProductItem(productName, 1, unitPrice));
    }

    public void removeWishlistItem(String productName) {
        wishlistMap.remove(productName);
    }

    public void clearWishlist() {
        wishlistMap.clear();
    }

    public void clearAll() {
        cartMap.clear();
        wishlistMap.clear();
    }
}
