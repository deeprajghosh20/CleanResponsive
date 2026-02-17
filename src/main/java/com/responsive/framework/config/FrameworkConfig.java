package com.responsive.framework.config;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration loader.
 * Reads from config.properties and supports system property overrides.
 */
@Data
public class FrameworkConfig {

    private static final Logger log = LoggerFactory.getLogger(FrameworkConfig.class);
    private static FrameworkConfig instance;

    private String baseUrl;
    private String browser;           // chromium | firefox | webkit
    private boolean headless;
    private boolean screenshotOnFailure;
    private boolean screenshotOnPass;
    private boolean videoOnFailure;
    private int defaultTimeout;       // milliseconds
    private int navigationTimeout;    // milliseconds
    private String screenshotDir;
    private String reportDir;
    private boolean parallelViewports;
    private int threadCount;
    private boolean slowMo;
    private int slowMoMs;
    private String environment;

    private FrameworkConfig() {
        loadProperties();
    }

    public static synchronized FrameworkConfig getInstance() {
        if (instance == null) {
            instance = new FrameworkConfig();
        }
        return instance;
    }

    private void loadProperties() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
                log.info("Loaded config.properties");
            } else {
                log.warn("config.properties not found — using defaults");
            }
        } catch (IOException e) {
            log.error("Failed to load config.properties", e);
        }

        // Resolve with system property override support (-Dkey=value)
        this.baseUrl           = resolve(props, "base.url", "https://example.com");
        this.browser           = resolve(props, "browser", "chromium");
        this.headless          = Boolean.parseBoolean(resolve(props, "headless", "true"));
        this.screenshotOnFailure = Boolean.parseBoolean(resolve(props, "screenshot.on.failure", "true"));
        this.screenshotOnPass  = Boolean.parseBoolean(resolve(props, "screenshot.on.pass", "false"));
        this.videoOnFailure    = Boolean.parseBoolean(resolve(props, "video.on.failure", "false"));
        this.defaultTimeout    = Integer.parseInt(resolve(props, "default.timeout.ms", "30000"));
        this.navigationTimeout = Integer.parseInt(resolve(props, "navigation.timeout.ms", "60000"));
        this.screenshotDir     = resolve(props, "screenshot.dir", "target/screenshots");
        this.reportDir         = resolve(props, "report.dir", "target/reports");
        this.parallelViewports = Boolean.parseBoolean(resolve(props, "parallel.viewports", "true"));
        this.threadCount       = Integer.parseInt(resolve(props, "thread.count", "4"));
        this.slowMo            = Boolean.parseBoolean(resolve(props, "slow.mo", "false"));
        this.slowMoMs          = Integer.parseInt(resolve(props, "slow.mo.ms", "100"));
        this.environment       = resolve(props, "environment", "staging");
    }

    private String resolve(Properties props, String key, String defaultValue) {
        // System property (-D) takes priority
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) return sysProp;
        return props.getProperty(key, defaultValue);
    }
}
