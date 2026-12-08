package com.example.theinternet.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class JavaScriptAlertsPage extends BasePage {
    private static final String PATH = "/javascript_alerts";
    private static final By ALERT_BUTTON = By.cssSelector("button[onclick='jsAlert()']");
    private static final By CONFIRM_BUTTON = By.cssSelector("button[onclick='jsConfirm()']");
    private static final By PROMPT_BUTTON = By.cssSelector("button[onclick='jsPrompt()']");
    private static final By RESULT = By.id("result");

    public JavaScriptAlertsPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the JavaScript Alerts page")
    public JavaScriptAlertsPage open() {
        navigateTo(url(PATH));
        return waitUntilLoaded();
    }

    @Step("Wait for the JavaScript Alerts page to be displayed")
    public JavaScriptAlertsPage waitUntilLoaded() {
        waitForUrl(url(PATH));
        wait.until(ExpectedConditions.visibilityOfElementLocated(ALERT_BUTTON));
        return this;
    }

    @Step("Trigger the JS Alert and accept it")
    public String triggerAlertAndAccept() {
        click(ALERT_BUTTON);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }

    @Step("Trigger the JS Confirm and dismiss it")
    public String triggerConfirmAndDismiss() {
        click(CONFIRM_BUTTON);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.dismiss();
        return text;
    }

    @Step("Trigger the JS Prompt and enter '{input}'")
    public String triggerPromptAndEnter(String input) {
        click(PROMPT_BUTTON);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.sendKeys(input);
        alert.accept();
        return text;
    }

    @Step("Read the result text")
    public String getResultText() {
        return getText(RESULT);
    }
}
