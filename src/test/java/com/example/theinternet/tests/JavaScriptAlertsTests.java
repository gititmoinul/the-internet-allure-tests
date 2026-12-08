package com.example.theinternet.tests;

import com.example.theinternet.pages.HomePage;
import com.example.theinternet.pages.JavaScriptAlertsPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Browser Dialogs")
@Feature("JavaScript Alerts")
public class JavaScriptAlertsTests extends BaseTest {
    @Test(description = "User can handle JS alert, confirm and prompt dialogs")
    @Severity(SeverityLevel.NORMAL)
    @Story("Handle native JavaScript dialogs")
    @Description("Opens the JavaScript Alerts page from Home, then accepts an alert, dismisses a confirm "
            + "and answers a prompt, verifying the result text after each dialog.")
    public void userCanHandleJavaScriptDialogs() {
        JavaScriptAlertsPage page = new HomePage(driver).open().openJavaScriptAlerts();

        Assert.assertEquals(page.triggerAlertAndAccept(), "I am a JS Alert", "Alert text");
        Assert.assertEquals(page.getResultText(), "You successfully clicked an alert", "Alert result");

        Assert.assertEquals(page.triggerConfirmAndDismiss(), "I am a JS Confirm", "Confirm text");
        Assert.assertEquals(page.getResultText(), "You clicked: Cancel", "Confirm result");

        Assert.assertEquals(page.triggerPromptAndEnter("Allure"), "I am a JS prompt", "Prompt text");
        Assert.assertEquals(page.getResultText(), "You entered: Allure", "Prompt result");
    }
}
