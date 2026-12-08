package com.example.theinternet.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class LoginPage extends BasePage {
    private static final String PATH = "/login";
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FLASH = By.id("flash");
    private static final By NON_EXISTENT_BUTTON = By.id("this-button-does-not-exist");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the Login page")
    public LoginPage open() {
        navigateTo(url(PATH));
        return waitUntilLoaded();
    }

    @Step("Wait for the Login page to be displayed")
    public LoginPage waitUntilLoaded() {
        waitForUrl(url(PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(USERNAME));
        return this;
    }

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        type(USERNAME, username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    @Step("Click the Login button")
    public void clickLogin() {
        click(LOGIN_BUTTON);
    }

    @Step("Log in as '{username}'")
    public SecureAreaPage loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return new SecureAreaPage(driver).waitUntilLoaded();
    }

    @Step("Submit credentials '{username}' and stay on the Login page")
    public LoginPage loginExpectingError(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        wait.until(ExpectedConditions.visibilityOfElementLocated(FLASH));
        return this;
    }

    @Step("Read the flash message")
    public String getFlashMessage() {
        return cleanFlash(getText(FLASH));
    }

    @Step("Click a button that does not exist (3 second explicit wait)")
    public void clickNonExistentButton() {
        click(NON_EXISTENT_BUTTON, Duration.ofSeconds(3));
    }
}
