package com.responsive.framework.config;

import lombok.Getter;

/**
 * Enum defining all popular viewport sizes for responsive testing.
 * Organized by category: Mobile, Tablet, Laptop, Desktop.
 */
@Getter
public enum Viewport {

    // ─── MOBILE PORTRAIT ───────────────────────────────────────────────────────
    IPHONE_SE(375, 667, DeviceType.MOBILE, "iPhone SE"),
    IPHONE_12(390, 844, DeviceType.MOBILE, "iPhone 12/13/14"),
    IPHONE_14_PRO_MAX(430, 932, DeviceType.MOBILE, "iPhone 14 Pro Max"),
    SAMSUNG_GALAXY_S21(360, 800, DeviceType.MOBILE, "Samsung Galaxy S21"),
    SAMSUNG_GALAXY_A51(412, 915, DeviceType.MOBILE, "Samsung Galaxy A51"),
    PIXEL_7(393, 851, DeviceType.MOBILE, "Google Pixel 7"),
    MOTO_G4(360, 640, DeviceType.MOBILE, "Moto G4"),

    // ─── MOBILE LANDSCAPE ──────────────────────────────────────────────────────
    IPHONE_12_LANDSCAPE(844, 390, DeviceType.MOBILE_LANDSCAPE, "iPhone 12 Landscape"),
    SAMSUNG_GALAXY_S21_LANDSCAPE(800, 360, DeviceType.MOBILE_LANDSCAPE, "Samsung Galaxy S21 Landscape"),

    // ─── TABLET PORTRAIT ────────────────────────────────────────────────────────
    IPAD_MINI(768, 1024, DeviceType.TABLET, "iPad Mini"),
    IPAD_AIR(820, 1180, DeviceType.TABLET, "iPad Air"),
    IPAD_PRO_11(834, 1194, DeviceType.TABLET, "iPad Pro 11\""),
    IPAD_PRO_12(1024, 1366, DeviceType.TABLET, "iPad Pro 12.9\""),
    SAMSUNG_TAB_S8(800, 1280, DeviceType.TABLET, "Samsung Galaxy Tab S8"),

    // ─── TABLET LANDSCAPE ───────────────────────────────────────────────────────
    IPAD_MINI_LANDSCAPE(1024, 768, DeviceType.TABLET_LANDSCAPE, "iPad Mini Landscape"),
    IPAD_PRO_12_LANDSCAPE(1366, 1024, DeviceType.TABLET_LANDSCAPE, "iPad Pro 12.9\" Landscape"),

    // ─── LAPTOP ─────────────────────────────────────────────────────────────────
    LAPTOP_SMALL(1280, 800, DeviceType.LAPTOP, "Small Laptop (1280x800)"),
    LAPTOP_STANDARD(1366, 768, DeviceType.LAPTOP, "Standard Laptop (1366x768)"),
    LAPTOP_LARGE(1440, 900, DeviceType.LAPTOP, "Large Laptop (1440x900)"),
    MACBOOK_PRO_13(1280, 832, DeviceType.LAPTOP, "MacBook Pro 13\""),
    MACBOOK_PRO_14(1512, 982, DeviceType.LAPTOP, "MacBook Pro 14\""),

    // ─── DESKTOP ────────────────────────────────────────────────────────────────
    DESKTOP_HD(1920, 1080, DeviceType.DESKTOP, "Desktop HD (1920x1080)"),
    DESKTOP_XGA(1024, 768, DeviceType.DESKTOP, "Desktop XGA (1024x768)"),
    DESKTOP_WXGA(1280, 1024, DeviceType.DESKTOP, "Desktop WXGA (1280x1024)"),
    DESKTOP_2K(2560, 1440, DeviceType.DESKTOP, "2K QHD (2560x1440)"),
    DESKTOP_4K(3840, 2160, DeviceType.DESKTOP, "4K UHD (3840x2160)");

    private final int width;
    private final int height;
    private final DeviceType deviceType;
    private final String displayName;

    Viewport(int width, int height, DeviceType deviceType, String displayName) {
        this.width = width;
        this.height = height;
        this.deviceType = deviceType;
        this.displayName = displayName;
    }

    public enum DeviceType {
        MOBILE, MOBILE_LANDSCAPE, TABLET, TABLET_LANDSCAPE, LAPTOP, DESKTOP
    }

    /** Returns all mobile viewports */
    public static Viewport[] getMobileViewports() {
        return new Viewport[]{IPHONE_SE, IPHONE_12, IPHONE_14_PRO_MAX,
                SAMSUNG_GALAXY_S21, SAMSUNG_GALAXY_A51, PIXEL_7, MOTO_G4};
    }

    /** Returns all tablet viewports */
    public static Viewport[] getTabletViewports() {
        return new Viewport[]{IPAD_MINI, IPAD_AIR, IPAD_PRO_11,
                IPAD_PRO_12, SAMSUNG_TAB_S8};
    }

    /** Returns all desktop/laptop viewports */
    public static Viewport[] getDesktopViewports() {
        return new Viewport[]{LAPTOP_STANDARD, LAPTOP_LARGE, MACBOOK_PRO_13,
                DESKTOP_HD, DESKTOP_WXGA};
    }

    /** Returns a curated "core" set covering all breakpoints */
    public static Viewport[] getCoreViewports() {
        return new Viewport[]{
            IPHONE_SE,          // xs mobile
            IPHONE_12,          // standard mobile
            IPHONE_14_PRO_MAX,  // large mobile
            IPAD_MINI,          // tablet portrait
            IPAD_PRO_12_LANDSCAPE, // tablet landscape
            LAPTOP_STANDARD,    // small laptop
            DESKTOP_HD          // full HD desktop
        };
    }

    @Override
    public String toString() {
        return String.format("%s [%dx%d]", displayName, width, height);
    }
}
