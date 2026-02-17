package com.responsive.framework.utils;

import com.microsoft.playwright.*;
import com.responsive.framework.config.FrameworkConfig;
import com.responsive.framework.config.Viewport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * LEAN BrowserManager — one Playwright + one Browser per thread (reused),
 * fresh BrowserContext + Page per test. Avoids spawning dozens of browser
 * processes and prevents VS Code / system crashes.
 *
 * Lifecycle:
 *   @BeforeClass  → BrowserManager.initPlaywright()
 *   @BeforeMethod → BrowserManager.newTestContext(viewport)
 *   @AfterMethod  → BrowserManager.closeTestContext()
 *   @AfterClass   → BrowserManager.shutdown()
 */
public class BrowserManager {

    private static final Logger log = LoggerFactory.getLogger(BrowserManager.class);
    private static final FrameworkConfig cfg = FrameworkConfig.getInstance();

    // One Playwright + Browser per thread — created once, reused across all tests
    private static final ThreadLocal<Playwright>     playwrightTL = new ThreadLocal<>();
    private static final ThreadLocal<Browser>        browserTL    = new ThreadLocal<>();

    // Fresh BrowserContext + Page created/destroyed per individual test
    private static final ThreadLocal<BrowserContext> contextTL    = new ThreadLocal<>();
    private static final ThreadLocal<Page>           pageTL       = new ThreadLocal<>();
    private static final ThreadLocal<Viewport>       viewportTL   = new ThreadLocal<>();

    // ── Suite-level: call ONCE per thread ────────────────────────────────────

    public static void initPlaywright() {
        if (playwrightTL.get() != null) return; // already initialised on this thread

        Playwright pw = Playwright.create();
        playwrightTL.set(pw);

        BrowserType.LaunchOptions opts = new BrowserType.LaunchOptions()
                .setHeadless(cfg.isHeadless());
        if (cfg.isSlowMo()) opts.setSlowMo(cfg.getSlowMoMs());

        Browser browser = switch (cfg.getBrowser().toLowerCase()) {
            case "firefox" -> pw.firefox().launch(opts);
            case "webkit"  -> pw.webkit().launch(opts);
            default        -> pw.chromium().launch(opts);
        };
        browserTL.set(browser);
        log.info("[Thread {}] Browser '{}' launched (headless={})",
                Thread.currentThread().getName(), cfg.getBrowser(), cfg.isHeadless());
    }

    // ── Test-level: call in @BeforeMethod / @AfterMethod ─────────────────────

    /**
     * Creates a fresh BrowserContext + Page sized to the given viewport.
     * The Browser process is REUSED — no new process is spawned.
     */
    public static Page newTestContext(Viewport viewport) {
        if (browserTL.get() == null) initPlaywright(); // lazy-init safety net

        viewportTL.set(viewport);

        Browser.NewContextOptions opts = new Browser.NewContextOptions()
                .setViewportSize(viewport.getWidth(), viewport.getHeight());

        switch (viewport.getDeviceType()) {
            case MOBILE, MOBILE_LANDSCAPE -> opts.setHasTouch(true).setIsMobile(true);
            case TABLET, TABLET_LANDSCAPE -> opts.setHasTouch(true).setIsMobile(false);
            default -> { /* desktop — no touch emulation */ }
        }

        BrowserContext ctx = browserTL.get().newContext(opts);
        Page page = ctx.newPage();
        page.setDefaultTimeout(cfg.getDefaultTimeout());
        page.setDefaultNavigationTimeout(cfg.getNavigationTimeout());

        contextTL.set(ctx);
        pageTL.set(page);

        log.debug("[{}] Context ready → {}x{}", Thread.currentThread().getName(),
                viewport.getWidth(), viewport.getHeight());
        return page;
    }

    /**
     * Closes only the current test's Page + BrowserContext.
     * The Browser + Playwright stay alive for the next test.
     */
    public static void closeTestContext() {
        closeSilently(pageTL);
        closeSilently(contextTL);
        pageTL.remove();
        contextTL.remove();
        viewportTL.remove();
    }

    /**
     * Full shutdown — call in @AfterClass or @AfterSuite only.
     */
    public static void shutdown() {
        closeTestContext();
        closeSilently(browserTL);
        closeSilently(playwrightTL);
        browserTL.remove();
        playwrightTL.remove();
        log.info("[Thread {}] Playwright shutdown complete", Thread.currentThread().getName());
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public static Page getPage() {
        Page p = pageTL.get();
        if (p == null) throw new IllegalStateException("No active page — call newTestContext() first.");
        return p;
    }

    public static Viewport getViewport() {
        return viewportTL.get();
    }

    // ── Screenshot ────────────────────────────────────────────────────────────

    public static Path captureScreenshot(String testName, String status) {
        try {
            Viewport vp = viewportTL.get();
            String safe = testName.replaceAll("[^a-zA-Z0-9_\\-]", "_");
            String name = String.format("%s_%s_%dx%d_%s.png", safe,
                    vp != null ? vp.name() : "UNKNOWN",
                    vp != null ? vp.getWidth() : 0,
                    vp != null ? vp.getHeight() : 0, status);

            Path dir = Paths.get(cfg.getScreenshotDir());
            Files.createDirectories(dir);
            Path out = dir.resolve(name);

            // fullPage=false is much faster and lighter than full-page screenshots
            getPage().screenshot(new Page.ScreenshotOptions().setPath(out).setFullPage(false));
            log.info("Screenshot → {}", out);
            return out;
        } catch (Exception e) {
            log.warn("Screenshot failed: {}", e.getMessage());
            return null;
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static <T extends AutoCloseable> void closeSilently(ThreadLocal<T> tl) {
        T obj = tl.get();
        if (obj == null) return;
        try {
            obj.close();
        } catch (Exception e) {
            log.debug("Close warning (safe to ignore): {}", e.getMessage());
        }
    }
}
