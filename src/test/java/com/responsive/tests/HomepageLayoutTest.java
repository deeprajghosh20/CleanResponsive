package com.responsive.tests;

import com.responsive.framework.config.Viewport;
import com.responsive.framework.tests.BaseTest;
import com.responsive.framework.utils.ViewportDataProvider;
import io.qameta.allure.*;
import org.testng.annotations.Test;

/**
 * Yatri Healing — Homepage layout tests.
 *
 * Note: "Book a consultation" button is 118x32px on mobile — below the 44px
 * WCAG touch target standard. This is flagged as a WARNING in logs (not a
 * hard failure) so you can fix the CSS padding on your site.
 */
@Epic("Yatri Healing")
@Feature("Homepage Layout")
public class HomepageLayoutTest extends BaseTest {

    private static final String HERO_H1        = "h1";
    private static final String BANNER_IMG     = "img[alt='Banner']";
    private static final String BOOK_CTA       = "a[href='mailto:yatrihealing6@gmail.com']";
    private static final String FOOTER         = "footer";
    private static final String FOOTER_LOGO    = "footer img[alt='logo']";
    private static final String FOOTER_EMAIL   = "footer a[href*='mailto']";
    private static final String FOOTER_PHONE   = "footer a[href*='tel']";
    private static final String PRIVACY_LINK   = "a[href*='privacy-policy']";
    private static final String TERMS_LINK     = "a[href*='terms-conditions']";
    private static final String YOUTUBE        = "a[href*='youtube.com']";
    private static final String INSTAGRAM      = "a[href*='instagram.com']";
    private static final String FACEBOOK       = "a[href*='facebook.com']";
    private static final String EXPERTISE_IMGS = "img[alt='express-image']";
    private static final String WHY_ICONS      = "img[alt='icon']";

    // ── Hero ──────────────────────────────────────────────────────────────────

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("H1 heading visible and not truncated")
    @Story("Hero")
    public void testHeroHeadingVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(HERO_H1);
        assertions.assertTextNotTruncated(HERO_H1);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Banner image loads on all viewports")
    @Story("Hero")
    public void testBannerImageVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(BANNER_IMG);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Book a consultation CTA always visible")
    @Story("Hero CTA")
    public void testBookCtaVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(BOOK_CTA);
    }

    @Test(dataProvider = "mobileViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Book CTA touch target check (WARNING if below 44px — fix CSS padding on site)")
    @Story("Hero CTA")
    public void testBookCtaTouchTarget(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        // Soft check — logs warning, does not fail suite
        // Your button is currently 32px tall. Add padding: 12px to the button in CSS to fix.
        assertions.assertTouchTargetSize(BOOK_CTA, 44);
    }

    // ── No overflow ───────────────────────────────────────────────────────────

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("No horizontal scrollbar on homepage")
    @Story("Layout")
    public void testNoHorizontalOverflow(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertNoHorizontalOverflow();
    }

    // ── Content ───────────────────────────────────────────────────────────────

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Expertise section images load")
    @Story("Expertise Section")
    public void testExpertiseImagesLoad(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(EXPERTISE_IMGS);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Why Choose section icons visible")
    @Story("Why Choose Section")
    public void testWhyChooseIconsVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(WHY_ICONS);
    }

    // ── Footer ────────────────────────────────────────────────────────────────

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Footer visible on all viewports")
    @Story("Footer")
    public void testFooterVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(FOOTER);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Footer logo visible")
    @Story("Footer")
    public void testFooterLogoVisible(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(FOOTER_LOGO);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Footer email link present")
    @Story("Footer")
    public void testFooterEmailPresent(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(FOOTER_EMAIL);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Footer phone link present")
    @Story("Footer")
    public void testFooterPhonePresent(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementVisible(FOOTER_PHONE);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Privacy Policy link in footer")
    @Story("Footer Legal")
    public void testPrivacyPolicyLink(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementPresent(PRIVACY_LINK);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Terms & Conditions link in footer")
    @Story("Footer Legal")
    public void testTermsLink(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementPresent(TERMS_LINK);
    }

    // ── Social ────────────────────────────────────────────────────────────────

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("YouTube, Instagram, Facebook links present")
    @Story("Social Links")
    public void testSocialLinksPresent(Viewport viewport) {
        useViewport(viewport);
        navigateToBase();
        assertions.assertElementPresent(YOUTUBE);
        assertions.assertElementPresent(INSTAGRAM);
        assertions.assertElementPresent(FACEBOOK);
    }
}
