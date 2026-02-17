package com.responsive.framework.tests;

import com.microsoft.playwright.Page;
import com.responsive.framework.config.FrameworkConfig;
import com.responsive.framework.config.Viewport;
import com.responsive.framework.listeners.ExtentReportListener;
import com.responsive.framework.utils.BrowserManager;
import com.responsive.framework.utils.ResponsiveAssertions;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * BaseTest — lean lifecycle management.
 *
 * Browser is launched ONCE per class (@BeforeClass), reused across all tests,
 * and torn down ONCE per class (@AfterClass). Each test gets a fresh
 * BrowserContext + Page (@BeforeMethod / @AfterMethod).
 *
 * This prevents VS Code crashes caused by spawning dozens of browser processes.
 */
public abstract class BaseTest {

    protected static final Logger log = LoggerFactory.getLogger(BaseTest.class);
    protected static final FrameworkConfig config = FrameworkConfig.getInstance();

    protected Page page;
    protected Viewport currentViewport;
    protected ResponsiveAssertions assertions;

    // ── Browser launched once per test class ─────────────────────────────────

    @BeforeClass(alwaysRun = true)
    public void initBrowser() {
        BrowserManager.initPlaywright();
    }

    @AfterClass(alwaysRun = true)
    public void shutdownBrowser() {
        BrowserManager.shutdown();
    }

    // ── Fresh context per test ────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    @Parameters("viewport")
    public void setUp(@Optional("DESKTOP_HD") String viewportName, Method method) {
        currentViewport = parseViewport(viewportName);
        log.info("▶ [{}] {}", currentViewport.getDisplayName(), method.getName());

        page = BrowserManager.newTestContext(currentViewport);
        assertions = new ResponsiveAssertions(page, currentViewport);

        ExtentReportListener.createTest(
                method.getName() + " [" + currentViewport.getDisplayName() + "]",
                currentViewport
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        boolean passed  = result.isSuccess();
        try {
            if (!passed && config.isScreenshotOnFailure()) {
                Path shot = BrowserManager.captureScreenshot(testName, "FAIL");
                attachToAllure(shot, "Failure Screenshot");
                ExtentReportListener.attachScreenshot(shot);
            } else if (passed && config.isScreenshotOnPass()) {
                attachToAllure(BrowserManager.captureScreenshot(testName, "PASS"), "Pass Screenshot");
            }

            if (passed) {
                ExtentReportListener.passTest("PASS on " + currentViewport.getDisplayName());
            } else {
                Throwable t = result.getThrowable();
                ExtentReportListener.failTest(t != null ? t.getMessage() : "Unknown failure");
            }
        } finally {
            BrowserManager.closeTestContext(); // closes context+page only — browser stays alive
            log.info("◼ [{}] {} → {}", currentViewport.getDisplayName(), testName,
                    passed ? "PASS" : "FAIL");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Use DOMCONTENTLOADED (not NETWORKIDLE) — much faster, avoids timeouts.
     */
    protected void navigateTo(String url) {
        page.navigate(url, new Page.NavigateOptions()
                .setWaitUntil(com.microsoft.playwright.options.WaitUntilState.DOMCONTENTLOADED));
    }

    protected void navigateToBase() {
        navigateTo(config.getBaseUrl());
    }

    /**
     * For DataProvider tests: switch viewport by creating a new context.
     * The browser process is NOT restarted.
     */
    protected void useViewport(Viewport viewport) {
        BrowserManager.closeTestContext();
        currentViewport = viewport;
        page = BrowserManager.newTestContext(viewport);
        assertions = new ResponsiveAssertions(page, viewport);
    }

    private void attachToAllure(Path path, String name) {
        if (path == null) return;
        try {
            byte[] bytes = Files.readAllBytes(path);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(bytes), ".png");
        } catch (Exception e) {
            log.debug("Allure attach skipped: {}", e.getMessage());
        }
    }

    private Viewport parseViewport(String name) {
        try {
            return Viewport.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Unknown viewport '{}', using DESKTOP_HD", name);
            return Viewport.DESKTOP_HD;
        }
    }
}
