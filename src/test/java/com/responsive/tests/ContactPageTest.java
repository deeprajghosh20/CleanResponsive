package com.responsive.tests;

import com.responsive.framework.config.Viewport;
import com.responsive.framework.tests.BaseTest;
import com.responsive.framework.utils.ViewportDataProvider;
import io.qameta.allure.*;
import org.testng.annotations.Test;

/**
 * Yatri Healing — Contact page tests.
 */
@Epic("Yatri Healing")
@Feature("Contact Page")
public class ContactPageTest extends BaseTest {

    private static final String CONTACT_URL = "https://yatrihealing.com/contact-us/";
    private static final String BODY        = "body";
    private static final String FOOTER      = "footer";
    private static final String EMAIL_LINK  = "a[href*='mailto']";
    private static final String PHONE_LINK  = "a[href*='tel']";

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Contact page loads on all viewports")
    @Story("Page Load")
    public void testContactPageLoads(Viewport viewport) {
        useViewport(viewport);
        navigateTo(CONTACT_URL);
        assertions.assertElementVisible(BODY);
        assertions.assertNoHorizontalOverflow();
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Email link present on contact page")
    @Story("Contact Links")
    public void testEmailLinkPresent(Viewport viewport) {
        useViewport(viewport);
        navigateTo(CONTACT_URL);
        assertions.assertElementPresent(EMAIL_LINK);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Phone link present on contact page")
    @Story("Contact Links")
    public void testPhoneLinkPresent(Viewport viewport) {
        useViewport(viewport);
        navigateTo(CONTACT_URL);
        assertions.assertElementPresent(PHONE_LINK);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Footer present on contact page")
    @Story("Layout")
    public void testFooterPresent(Viewport viewport) {
        useViewport(viewport);
        navigateTo(CONTACT_URL);
        assertions.assertElementVisible(FOOTER);
    }

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("No horizontal overflow on contact page")
    @Story("Layout")
    public void testNoOverflow(Viewport viewport) {
        useViewport(viewport);
        navigateTo(CONTACT_URL);
        assertions.assertNoHorizontalOverflow();
    }

    @Test(dataProvider = "mobileViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Contact links touch target check (WARNING if below 44px)")
    @Story("Mobile")
    public void testContactTouchTargets(Viewport viewport) {
        useViewport(viewport);
        navigateTo(CONTACT_URL);
        // Soft check — logs warning only, does not fail the suite
        assertions.assertTouchTargetSize(EMAIL_LINK, 44);
        assertions.assertTouchTargetSize(PHONE_LINK, 44);
    }
}
