package com.opencart.enums;

/**
 * Fixed OpenCart store navigation category names and path IDs.
 */
public enum CategoryName {
    DESKTOPS("Desktops", "20"),
    PC("PC", "20_26"),
    MAC("Mac", "20_27"),
    LAPTOPS_AND_NOTEBOOKS("Laptops & Notebooks", "18"),
    COMPONENTS("Components", "25"),
    TABLETS("Tablets", "57"),
    SOFTWARE("Software", "17"),
    PHONES_AND_PDAS("Phones & PDAs", "24"),
    CAMERAS("Cameras", "33"),
    MP3_PLAYERS("MP3 Players", "34");

    private final String displayName;
    private final String pathId;

    CategoryName(String displayName, String pathId) {
        this.displayName = displayName;
        this.pathId = pathId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPathId() {
        return pathId;
    }
}
