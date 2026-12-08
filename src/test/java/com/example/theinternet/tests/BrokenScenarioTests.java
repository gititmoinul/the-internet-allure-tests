package com.example.theinternet.tests;

import com.example.theinternet.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("Authentication")
@Feature("Form Authentication")
public class BrokenScenarioTests extends BaseTest {
    @Test(description = "INTENTIONAL BROKEN: interacts with a locator that does not exist")
    @Severity(SeverityLevel.MINOR)
    @Story("Missing element handling")
    @Description("Opens /login and clicks an element that is not in the DOM with a 3 second explicit wait. "
            + "The unhandled TimeoutException (a WebDriverException) -> Allure 'Test defects' / Broken.")
    public void clickingNonExistentElementIntentionallyBreaks() {
        new LoginPage(driver).open().clickNonExistentButton();
    }
}
