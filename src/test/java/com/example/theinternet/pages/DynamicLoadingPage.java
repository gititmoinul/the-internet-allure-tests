package com.example.theinternet.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DynamicLoadingPage extends BasePage {
    private static final String PATH = "/dynamic_loading/1";
    private static final By START_BUTTON = By.cssSelector("#start button");
    private static final By FINISH_TEXT = By.cssSelector("#finish h4");

    public DynamicLoadingPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Dynamic Loading - Example 1 (hidden element)")
    public DynamicLoadingPage open() {
        navigateTo(url(PATH));
        waitForUrl(url(PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(START_BUTTON));
        return this;
    }

    @Step("Click Start")
    public DynamicLoadingPage clickStart() {
        click(START_BUTTON);
        return this;
    }

    @Step("Wait for the dynamically loaded text (up to 20 seconds)")
    public String waitForFinishText() {
        return new WebDriverWait(driver, Duration.ofSeconds(20))
                .until(ExpectedConditions.visibilityOfElementLocated(FINISH_TEXT))
                .getText();
    }
}
