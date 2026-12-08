package com.example.theinternet.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {
    private static final By HEADING = By.cssSelector("h1.heading");
    private static final By FORM_AUTH_LINK = By.linkText("Form Authentication");
    private static final By JS_ALERTS_LINK = By.linkText("JavaScript Alerts");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the Home page")
    public HomePage open() {
        navigateTo(url("/"));
        waitForUrl(url("/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING));
        return this;
    }

    @Step("Read the Home page heading")
    public String getHeading() {
        return getText(HEADING);
    }

    @Step("Open 'Form Authentication' from the Home page")
    public LoginPage openFormAuthentication() {
        click(FORM_AUTH_LINK);
        return new LoginPage(driver).waitUntilLoaded();
    }

    @Step("Open 'JavaScript Alerts' from the Home page")
    public JavaScriptAlertsPage openJavaScriptAlerts() {
        click(JS_ALERTS_LINK);
        return new JavaScriptAlertsPage(driver).waitUntilLoaded();
    }
}
