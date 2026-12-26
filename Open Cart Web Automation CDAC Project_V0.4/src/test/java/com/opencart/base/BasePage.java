package com.opencart.base;

import java.util.Objects;

import com.microsoft.playwright.Page;
import com.opencart.elements.Elements;

/**
 * Provides shared Playwright Page, Elements wrapper, and common navigation
 * helpers to all Page Object classes.
 */
public class BasePage {

    protected final Page page;
    protected final Elements elements;

    public BasePage(Page page) {
        this.page = Objects.requireNonNull(page, "page must not be null");
        this.elements = new Elements(page);
    }

    public String getPageTitle() {
        return page.title();
    }

    public String getCurrentUrl() {
        return page.url();
    }

    /**
     * Escapes regex metacharacters for JS RegExp compatibility (avoids Java's \Q...\E).
     */
    protected static String escapeRegex(String literal) {
        return literal.replaceAll("[.*+?^${}()|\\[\\]\\\\]", "\\\\$0");
    }
}
