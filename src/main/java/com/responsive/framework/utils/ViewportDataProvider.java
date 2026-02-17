package com.responsive.framework.utils;

import com.responsive.framework.config.Viewport;
import org.testng.annotations.DataProvider;

/**
 * TestNG DataProviders for viewport parameterization.
 *
 * Usage in tests:
 *   @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
 *   public void myTest(Viewport viewport) { ... }
 */
public class ViewportDataProvider {

    /**
     * 7 carefully curated viewports covering all major breakpoints.
     * Best for general responsive validation.
     */
    @DataProvider(name = "coreViewports")
    public static Object[][] coreViewports() {
        return toDataProvider(Viewport.getCoreViewports());
    }

    /**
     * All mobile portrait/landscape viewports.
     */
    @DataProvider(name = "mobileViewports")
    public static Object[][] mobileViewports() {
        return toDataProvider(Viewport.getMobileViewports());
    }

    /**
     * All tablet viewports (portrait and landscape).
     */
    @DataProvider(name = "tabletViewports")
    public static Object[][] tabletViewports() {
        return toDataProvider(Viewport.getTabletViewports());
    }

    /**
     * Desktop and laptop viewports.
     */
    @DataProvider(name = "desktopViewports")
    public static Object[][] desktopViewports() {
        return toDataProvider(Viewport.getDesktopViewports());
    }

    /**
     * All defined viewports — use sparingly (slow).
     */
    @DataProvider(name = "allViewports")
    public static Object[][] allViewports() {
        return toDataProvider(Viewport.values());
    }

    /**
     * Quick smoke set: one viewport per category.
     */
    @DataProvider(name = "smokeViewports")
    public static Object[][] smokeViewports() {
        return toDataProvider(new Viewport[]{
            Viewport.IPHONE_12,
            Viewport.IPAD_AIR,
            Viewport.DESKTOP_HD
        });
    }

    private static Object[][] toDataProvider(Viewport[] viewports) {
        Object[][] data = new Object[viewports.length][1];
        for (int i = 0; i < viewports.length; i++) {
            data[i][0] = viewports[i];
        }
        return data;
    }
}
