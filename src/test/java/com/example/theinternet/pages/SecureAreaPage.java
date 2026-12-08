package com.example.theinternet.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SecureAreaPage extends BasePage {
    private static final String PATH = "/secure";
    private static final By HEADER = By.cssSelector("h2");
    private static final By FLASH = By.id("flash");
    private static final By LOGOUT_BUTTON = By.cssSelector("a[href='/logout']");

    public SecureAreaPage(WebDriver driver) {
        super(driver);
    }

    @Step("Wait for the Secure Area page to be displayed")
    public SecureAreaPage waitUntilLoaded() {
        waitForUrl(url(PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(HEADER));
        return this;
    }

    @Step("Read the Secure Area header")
    public String getHeaderText() {
        return getText(HEADER);
    }

    @Step("Read the Secure Area flash banner")
    public String getFlashMessage() {
        return cleanFlash(getText(FLASH));
    }

    @Step("Click Logout")
    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        return new LoginPage(driver).waitUntilLoaded();
    }
}
