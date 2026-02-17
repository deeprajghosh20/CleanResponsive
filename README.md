# 🖥️ Responsive Testing Framework
**Java + Playwright + TestNG + Allure/Extent Reports**

A production-ready automation framework that validates responsive UI across all popular viewports — from iPhone SE to 4K desktop — with parallel execution, rich reporting, and smart layout assertions.

---

## 📋 Table of Contents
1. [Selenium vs Playwright — Decision Guide](#-selenium-vs-playwright)
2. [Framework Architecture](#-framework-architecture)
3. [Supported Viewports](#-supported-viewports)
4. [Prerequisites & Setup](#-prerequisites--setup)
5. [Running Tests](#-running-tests)
6. [Writing Your Own Tests](#-writing-your-own-tests)
7. [Configuration Reference](#-configuration-reference)
8. [Available Assertions](#-available-assertions)
9. [Reports](#-reports)

---

## ⚡ Selenium vs Playwright

> **Recommendation: Use Playwright** for responsive testing. Here's the full comparison:

| Capability | Playwright | Selenium |
|---|---|---|
| **Viewport control** | `setViewportSize()` — built-in, per-context | `manage().window().setSize()` — global, race-prone in parallel |
| **Mobile emulation** | Native: touch, isMobile, viewport, UA | Needs ChromeOptions hacks; Firefox/Safari limited |
| **Auto-wait** | ✅ Built-in smart waits for all actions | ❌ Manual `WebDriverWait` everywhere |
| **Parallel safety** | Thread-local `BrowserContext` per test | Shared WebDriver state — tricky to isolate |
| **Screenshot quality** | Full-page, element-level, video recording | Full-page requires third-party libs |
| **Multi-browser** | Chromium, Firefox, WebKit (Safari engine) | Chrome, Firefox, Safari, Edge |
| **Speed** | 2–4× faster than Selenium | Slower due to HTTP round-trips |
| **Setup** | Zero-config: `playwright install` | ChromeDriver/GeckoDriver version management |
| **Network interception** | ✅ Built-in route interception | ❌ Not native |
| **Java API maturity** | Stable since 1.8 (2021) | Very mature (15+ years) |
| **Community/Jobs** | Growing rapidly | Very large ecosystem |

### When to Choose Selenium Instead
- Your team has deep Selenium expertise and existing page object library
- You need to test on real mobile devices via Appium
- You require Sauce Labs/BrowserStack grid integration (both work, but Selenium has more docs)
- You must support Internet Explorer

**Verdict for responsive testing: Playwright wins clearly.** Viewport isolation, mobile emulation, speed, and auto-wait are all directly relevant to responsive UI validation.

---

## 🏗️ Framework Architecture

```
responsive-test-framework/
├── src/main/java/com/responsive/framework/
│   ├── config/
│   │   ├── FrameworkConfig.java       ← Singleton config (properties + -D overrides)
│   │   └── Viewport.java             ← All 25 viewports as enum with device metadata
│   ├── tests/
│   │   └── BaseTest.java             ← Parent class: browser lifecycle + screenshot
│   ├── utils/
│   │   ├── BrowserManager.java       ← Thread-local Playwright lifecycle manager
│   │   ├── ResponsiveAssertions.java ← 15+ viewport-aware assertion methods
│   │   └── ViewportDataProvider.java ← TestNG @DataProvider sets (core/mobile/tablet/all)
│   └── listeners/
│       └── ExtentReportListener.java ← Auto HTML report with screenshots + device tags
├── src/test/java/com/responsive/tests/
│   ├── NavigationBarTest.java        ← Example: nav/hamburger responsive tests
│   └── HomepageLayoutTest.java       ← Example: layout column/stacking tests
├── src/test/resources/
│   ├── testng.xml                    ← Suite file with parallel viewport execution
│   └── config.properties             ← Base configuration
└── .vscode/
    ├── launch.json                   ← Debug configurations
    ├── settings.json                 ← Java + Maven settings
    └── extensions.json               ← Recommended extensions
```

---

## 📱 Supported Viewports

### Mobile (Portrait)
| Enum | Dimensions | Device |
|------|-----------|--------|
| `IPHONE_SE` | 375×667 | iPhone SE |
| `IPHONE_12` | 390×844 | iPhone 12/13/14 |
| `IPHONE_14_PRO_MAX` | 430×932 | iPhone 14 Pro Max |
| `SAMSUNG_GALAXY_S21` | 360×800 | Samsung Galaxy S21 |
| `SAMSUNG_GALAXY_A51` | 412×915 | Samsung Galaxy A51 |
| `PIXEL_7` | 393×851 | Google Pixel 7 |
| `MOTO_G4` | 360×640 | Moto G4 |

### Tablet
| Enum | Dimensions | Device |
|------|-----------|--------|
| `IPAD_MINI` | 768×1024 | iPad Mini |
| `IPAD_AIR` | 820×1180 | iPad Air |
| `IPAD_PRO_11` | 834×1194 | iPad Pro 11" |
| `IPAD_PRO_12` | 1024×1366 | iPad Pro 12.9" |
| `SAMSUNG_TAB_S8` | 800×1280 | Samsung Tab S8 |

### Laptop / Desktop
| Enum | Dimensions | Label |
|------|-----------|-------|
| `LAPTOP_STANDARD` | 1366×768 | Standard Laptop |
| `LAPTOP_LARGE` | 1440×900 | Large Laptop |
| `MACBOOK_PRO_14` | 1512×982 | MacBook Pro 14" |
| `DESKTOP_HD` | 1920×1080 | Full HD |
| `DESKTOP_2K` | 2560×1440 | 2K QHD |
| `DESKTOP_4K` | 3840×2160 | 4K UHD |

---

## 🔧 Prerequisites & Setup

### 1. Requirements
- **Java 17+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- **VS Code** with the Java Extension Pack

### 2. Install VS Code Extensions
Open VS Code → `Ctrl+Shift+P` → "Extensions: Show Recommended Extensions" → Install All

Or manually install:
- `vscjava.vscode-java-pack`
- `vscjava.vscode-maven`
- `vscjava.vscode-java-test`

### 3. Install Dependencies + Playwright Browsers
```bash
# Install Maven dependencies
mvn clean install -DskipTests

# Install Playwright browser binaries (one-time)
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"

# Or install specific browsers only:
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

### 4. Configure Your Application URL
Edit `src/test/resources/config.properties`:
```properties
base.url=https://your-app.com
```

Or override at runtime:
```bash
mvn test -Dbase.url=https://staging.your-app.com
```

---

## ▶️ Running Tests

### Run Full Suite (Parallel)
```bash
mvn test
```

### Run on Specific Browser
```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=webkit     # Safari engine
mvn test -Dbrowser=chromium   # Default
```

### Run with Visible Browser (Debug)
```bash
mvn test -Dheadless=false -Dslow.mo=true -Dslow.mo.ms=300
```

### Run a Single Test Class
```bash
mvn test -Dtest=NavigationBarTest
mvn test -Dtest=HomepageLayoutTest#testNoHorizontalOverflow
```

### Run Only Mobile Viewports
```bash
# Edit testng.xml to include only mobile <test> blocks, then:
mvn test
```

### Override Base URL (Point to Any Environment)
```bash
mvn test -Dbase.url=https://prod.your-app.com -Denvironment=production
mvn test -Dbase.url=http://localhost:3000 -Denvironment=local
```

---

## ✏️ Writing Your Own Tests

### Step 1: Create a Test Class
```java
package com.responsive.tests;

import com.responsive.framework.config.Viewport;
import com.responsive.framework.tests.BaseTest;
import com.responsive.framework.utils.ViewportDataProvider;
import io.qameta.allure.*;
import org.testng.annotations.Test;

@Epic("Responsive UI")
@Feature("Product Page")
public class ProductPageTest extends BaseTest {

    @Test(dataProvider = "coreViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Product image is visible and doesn't overflow")
    public void testProductImageVisibility(Viewport viewport) {
        initForViewport(viewport);  // required when using DataProvider
        page.navigate(config.getBaseUrl() + "/products/123");

        assertions.assertElementVisible(".product-image");
        assertions.assertNoHorizontalOverflow();
        assertions.assertNoOverflow(".product-container", ".product-image");
    }

    @Test(dataProvider = "mobileViewports", dataProviderClass = ViewportDataProvider.class)
    @Description("Add to Cart button meets touch target size on mobile")
    public void testAddToCartTouchTarget(Viewport viewport) {
        initForViewport(viewport);
        page.navigate(config.getBaseUrl() + "/products/123");

        assertions.assertTouchTargetSize(".add-to-cart-btn", 44);
    }
}
```

### Step 2: Add to testng.xml
```xml
<test name="Product Page — Mobile" parallel="methods" thread-count="3">
    <parameter name="viewport" value="IPHONE_12"/>
    <classes>
        <class name="com.responsive.tests.ProductPageTest"/>
    </classes>
</test>
```

### DataProvider Sets Available
| DataProvider | Viewports |
|---|---|
| `smokeViewports` | iPhone 12, iPad Air, Desktop HD (3 viewports) |
| `coreViewports` | 7 viewports spanning all breakpoints |
| `mobileViewports` | All 7 mobile viewports |
| `tabletViewports` | All 5 tablet viewports |
| `desktopViewports` | 5 laptop/desktop viewports |
| `allViewports` | All 25 defined viewports |

---

## ⚙️ Configuration Reference

| Property | Default | Description |
|---|---|---|
| `base.url` | `https://your-app.com` | Application base URL |
| `browser` | `chromium` | Browser: `chromium`, `firefox`, `webkit` |
| `headless` | `true` | Run headless (`false` to see browser) |
| `screenshot.on.failure` | `true` | Auto screenshot on test failure |
| `screenshot.on.pass` | `false` | Screenshot on pass too |
| `video.on.failure` | `false` | Record video for failed tests |
| `default.timeout.ms` | `30000` | Element wait timeout |
| `navigation.timeout.ms` | `60000` | Page load timeout |
| `screenshot.dir` | `target/screenshots` | Screenshot output path |
| `report.dir` | `target/reports` | HTML report output path |
| `thread.count` | `4` | Parallel thread count |
| `slow.mo` | `false` | Enable slow motion |
| `slow.mo.ms` | `100` | Milliseconds between actions |

---

## 🔍 Available Assertions

All assertions include the viewport name in failure messages for instant diagnosis.

| Method | Description |
|---|---|
| `assertElementVisible(selector)` | Element is visible in DOM |
| `assertElementHidden(selector)` | Element is hidden/absent |
| `assertNoHorizontalOverflow()` | No page-level horizontal scroll |
| `assertNoOverflow(parent, child)` | Child element fits within parent |
| `assertVerticallyStacked(sel1, sel2, ...)` | Elements stacked top-to-bottom (mobile layout) |
| `assertOnSameRow(sel1, sel2, ...)` | Elements on same horizontal row (desktop layout) |
| `assertMinWidth(selector, px)` | Element width >= px |
| `assertFullWidth(selector)` | Element is >= 90% of viewport width |
| `assertTouchTargetSize(selector, px)` | All matching elements are at least px×px |
| `assertCssProperty(selector, prop, value)` | Computed CSS property equals value |
| `assertTextNotTruncated(selector)` | Text not clipped with ellipsis |
| `assertHamburgerMenuBehavior(burger, nav)` | Auto-adapts: hamburger on mobile, full nav on desktop |

---

## 📊 Reports

After running tests, open:

| Report | Location |
|---|---|
| **Extent HTML** | `target/reports/responsive-report-{timestamp}.html` |
| **Allure Results** | `target/allure-results/` |
| **Screenshots** | `target/screenshots/` |

### Generate Allure Report
```bash
mvn allure:serve       # Opens in browser automatically
mvn allure:report      # Generates to target/site/allure-maven-plugin/
```

---

## 💡 Tips

- **Start with `coreViewports`** — covers all breakpoints with only 7 runs
- **Use `-Dheadless=false -Dslow.mo=true`** when debugging a failing test locally
- **Prefix selectors with `data-testid`** attributes for stable selectors
- **Separate mobile/desktop tests** using `@Test(groups = "mobile")` for faster targeted runs
- **CI/CD**: Add `mvn test -Dheadless=true` to your GitHub Actions / Jenkins pipeline
