package com.example.theinternet.pages;

import com.example.theinternet.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_TIMEOUT);
    }

    protected String url(String path) {
        return Config.baseUrl() + path;
    }

    @Step("Navigate to {url}")
    protected void navigateTo(String url) {
        driver.get(url);
    }

    @Step("Wait until the URL is exactly {expectedUrl}")
    protected void waitForUrl(String expectedUrl) {
        wait.until(ExpectedConditions.urlToBe(expectedUrl));
    }

    @Step("Click element {locator}")
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    @Step("Click element {locator} (explicit wait: {timeout})")
    protected void click(By locator, Duration timeout) {
        new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    // The typed text is deliberately not part of the step name (passwords must not leak into the report)
    @Step("Type text into {locator}")
    protected void type(By locator, String text) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    @Step("Read text of {locator}")
    protected String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    /** Removes the close "x" glyph that the-internet appends to flash messages. */
    protected static String cleanFlash(String raw) {
        return raw.replace("\u00d7", "").trim();
    }
}
