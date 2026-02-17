package com.responsive.tests;

import com.responsive.framework.config.Viewport;
import com.responsive.framework.tests.BaseTest;
import com.responsive.framework.utils.ViewportDataProvider;
import io.qameta.allure.*;
import org.testng.annotations.Test;

/**
 * Yatri Healing — Navigation tests.
 *
 * Key fix: nav links (Blog, Testimonials, Contact) are inside a hamburger
 * menu on mobile — they exist in the DOM but are CSS-hidden on desktop
 * at some breakpoints. Using assertElementPresent (DOM check) instead of
 * assertElementVisible (rendered check) for those links.
 */
@Epic("Yatri Healing")
@Feature("Navigation")
public class NavigationBarTest extends BaseTest {

    // Verified from HTML
    private static final String LOGO             = "img[alt='logo']";
    private static final String CONTACT_LINK     = "a[href='https://yatrihealing.com/contact-us/']";
    private static final String BLOG_LINK        = "a[href='https://yatrihealing.com/blogs/']";
    private static final String TESTIMONIALS_LINK = "a[href='https://yatrihealing.com/testimonials/']";
    private static final String PHONE_LINK       = "a[href*='tel']";
    private static final String HEADER           = "header";

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Logo visible on all viewports")
    @Story("Logo")
    public void testLogoVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(LOGO);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Contact Us link exists in DOM on all viewports")
    @Story("Nav Links")
    public void testContactLinkPresent(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        // Use assertElementPresent — link may be hidden in hamburger menu
        assertions.assertElementPresent(CONTACT_LINK);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Blog link exists in DOM on all viewports")
    @Story("Nav Links")
    public void testBlogLinkPresent(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementPresent(BLOG_LINK);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Testimonials link exists in DOM on all viewports")
    @Story("Nav Links")
    public void testTestimonialsLinkPresent(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        // This link is in the hamburger menu — CSS hidden on desktop, use DOM check
        assertions.assertElementPresent(TESTIMONIALS_LINK);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("No horizontal overflow in page")
    @Story("Layout")
    public void testNoOverflow(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertNoHorizontalOverflow();
    }

    @Test(dataProvider = "mobileViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Phone link present on mobile for click-to-call")
    @Story("Mobile")
    public void testPhoneLinkOnMobile(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(PHONE_LINK);
    }

    @Test(dataProvider = "mobileViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Header is full width on mobile")
    @Story("Mobile")
    public void testHeaderFullWidthMobile(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertFullWidth(HEADER);
    }
}
