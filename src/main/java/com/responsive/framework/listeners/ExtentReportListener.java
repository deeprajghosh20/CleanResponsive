package com.responsive.framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.responsive.framework.config.FrameworkConfig;
import com.responsive.framework.config.Viewport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Extent Report listener — implements BOTH ITestListener and ISuiteListener.
 *
 * KEY FIX: extent is initialised ONCE at suite start (ISuiteListener.onStart),
 * and flushed ONCE at suite finish. Previously it was re-initialised per
 * <test> block which caused race conditions and blank reports when parallel=true.
 *
 * Register in testng.xml:
 *   <listeners>
 *     <listener class-name="com.responsive.framework.listeners.ExtentReportListener"/>
 *   </listeners>
 */
public class ExtentReportListener implements ITestListener, ISuiteListener {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportListener.class);
    private static final FrameworkConfig config = FrameworkConfig.getInstance();

    // Single shared instance — initialised once for the whole suite
    private static volatile ExtentReports extent;
    private static volatile String reportPath;

    // Per-thread test node
    private static final ThreadLocal<ExtentTest> testTL = new ThreadLocal<>();

    // ── ISuiteListener — fires ONCE for the whole suite ───────────────────────

    @Override
    public synchronized void onStart(ISuite suite) {
        if (extent != null) return; // already initialised (safety guard)
        try {
            Path dir = Paths.get(config.getReportDir());
            Files.createDirectories(dir);

            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            reportPath = dir.resolve("responsive-report-" + ts + ".html").toString();

            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle("Yatri Healing — Responsive Test Report");
            spark.config().setReportName("Responsive Testing — " + suite.getName());
            spark.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Site", config.getBaseUrl());
            extent.setSystemInfo("Browser", config.getBrowser());
            extent.setSystemInfo("Environment", config.getEnvironment());
            extent.setSystemInfo("Framework", "Playwright + Java 21 + TestNG");

            log.info("✅ Extent Report initialised → {}", reportPath);
        } catch (IOException e) {
            log.error("❌ Failed to create report directory", e);
        }
    }

    @Override
    public synchronized void onFinish(ISuite suite) {
        if (extent != null) {
            extent.flush();
            log.info("✅ Report saved → {}", reportPath);
        }
    }

    // ── ITestListener — fires per test method ─────────────────────────────────

    @Override public void onStart(ITestContext context) { /* handled by ISuiteListener */ }
    @Override public void onFinish(ITestContext context) { /* handled by ISuiteListener */ }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest t = testTL.get();
        if (t != null) t.log(Status.PASS, "PASS ✓");
        testTL.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest t = testTL.get();
        if (t != null) {
            Throwable ex = result.getThrowable();
            t.log(Status.FAIL, ex != null ? ex.getMessage() : "Test failed");
        }
        testTL.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest t = testTL.get();
        if (t != null) t.log(Status.SKIP, "Skipped");
        testTL.remove();
    }

    @Override public void onTestStart(ITestResult result) { /* BaseTest.setUp handles this */ }

    // ── Public API called from BaseTest ───────────────────────────────────────

    public static void createTest(String testName, Viewport viewport) {
        if (extent == null) return;
        ExtentTest t = extent.createTest(testName)
                .assignCategory(viewport.getDeviceType().name())
                .assignCategory(viewport.getDisplayName());
        t.info("Viewport: " + viewport);
        testTL.set(t);
    }

    public static void passTest(String msg) {
        ExtentTest t = testTL.get();
        if (t != null) t.log(Status.PASS, msg);
    }

    public static void failTest(String msg) {
        ExtentTest t = testTL.get();
        if (t != null) t.log(Status.FAIL, msg);
    }

    public static void attachScreenshot(Path path) {
        ExtentTest t = testTL.get();
        if (t == null || path == null) return;
        try {
            t.addScreenCaptureFromPath(path.toAbsolutePath().toString());
        } catch (Exception e) {
            log.debug("Screenshot attach skipped: {}", e.getMessage());
        }
    }

    public static void info(String msg) {
        ExtentTest t = testTL.get();
        if (t != null) t.info(msg);
    }
}
