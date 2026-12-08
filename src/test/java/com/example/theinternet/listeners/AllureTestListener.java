package com.example.theinternet.listeners;

import com.example.theinternet.config.Config;
import com.example.theinternet.driver.DriverFactory;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IHookCallBack;
import org.testng.IHookable;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Registered in testng.xml. Responsibilities:
 *  - screenshot for PASSED, FAILED and BROKEN tests (+ URL, console log, page source on errors)
 *  - writes categories.json and environment.properties into the Allure results directory
 */
public class AllureTestListener implements ITestListener, IHookable, ISuiteListener {
    private static final Logger LOG = LoggerFactory.getLogger(AllureTestListener.class);
    private static final String EVIDENCE_ATTR = "allure.evidence.attached";

    // ---------------------------------------------------------------- IHookable
    @Override
    public void run(IHookCallBack callBack, ITestResult testResult) {
        callBack.runTestMethod(testResult); // TestNG stores any exception in testResult
        captureEvidence(testResult);
    }

    // ------------------------------------------------------------ ITestListener
    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START  {}", result.getMethod().getQualifiedName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASSED {}", result.getMethod().getQualifiedName());
        captureEvidence(result); // fallback, no-op if hook already ran
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("{} {}", result.getThrowable() instanceof AssertionError ? "FAILED" : "BROKEN",
                result.getMethod().getQualifiedName(), result.getThrowable());
        captureEvidence(result); // fallback, no-op if hook already ran
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIPPED {}", result.getMethod().getQualifiedName());
    }

    // ----------------------------------------------------------- ISuiteListener
    @Override
    public void onStart(ISuite suite) {
        try {
            Path dir = resultsDir();
            Files.createDirectories(dir);
            try (InputStream in = AllureTestListener.class.getResourceAsStream("/categories.json")) {
                if (in != null) {
                    Files.copy(in, dir.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
                } else {
                    LOG.warn("categories.json not found on classpath");
                }
            }
        } catch (IOException e) {
            LOG.error("Could not copy categories.json", e);
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        try {
            Path dir = resultsDir();
            Files.createDirectories(dir);
            List<String> lines = List.of(
                    "Base.URL=" + Config.baseUrl(),
                    "Browser=" + DriverFactory.getBrowserInfo(),
                    "OS=" + System.getProperty("os.name") + " " + System.getProperty("os.version"),
                    "Java.Version=" + System.getProperty("java.version"),
                    "Execution.Mode=" + (Config.isHeadless() ? "Headless" : "Headed"));
            Files.write(dir.resolve("environment.properties"), lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.error("Could not write environment.properties", e);
        }
    }

    // ------------------------------------------------------------------ helpers
    private static Path resultsDir() {
        return Paths.get(System.getProperty("allure.results.directory", "target/allure-results"));
    }

    private void captureEvidence(ITestResult result) {
        if (result.getAttribute(EVIDENCE_ATTR) != null) {
            return;
        }
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            return;
        }
        result.setAttribute(EVIDENCE_ATTR, Boolean.TRUE);

        Throwable error = result.getThrowable();
        String status = error == null ? "PASSED" : (error instanceof AssertionError ? "FAILED" : "BROKEN");

        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            attachScreenshot("Screenshot - " + status, png);
        } catch (Exception e) {
            LOG.warn("Screenshot could not be taken: {}", e.getMessage());
        }

        if (error != null) {
            try {
                attachPageUrl(driver.getCurrentUrl());
            } catch (Exception e) {
                LOG.warn("URL could not be read: {}", e.getMessage());
            }
            try {
                List<LogEntry> entries = driver.manage().logs().get(LogType.BROWSER).getAll();
                String logs = entries.isEmpty()
                        ? "No browser console messages."
                        : entries.stream().map(LogEntry::toString).collect(Collectors.joining("\n"));
                attachConsoleLogs(logs);
            } catch (Exception e) {
                attachConsoleLogs("Browser console logs unavailable: " + e.getMessage());
            }
            try {
                String source = driver.getPageSource();
                attachPageSource(source.length() > 5000 ? source.substring(0, 5000) + "\n... [truncated]" : source);
            } catch (Exception e) {
                LOG.warn("Page source could not be read: {}", e.getMessage());
            }
        }
    }

    @Attachment(value = "{name}", type = "image/png")
    public static byte[] attachScreenshot(String name, byte[] png) {
        return png;
    }

    @Attachment(value = "Page URL", type = "text/plain")
    public static String attachPageUrl(String url) {
        return url;
    }

    @Attachment(value = "Browser console logs", type = "text/plain")
    public static String attachConsoleLogs(String logs) {
        return logs;
    }

    @Attachment(value = "Page source (first 5000 chars)", type = "text/plain")
    public static String attachPageSource(String source) {
        return source;
    }
}
