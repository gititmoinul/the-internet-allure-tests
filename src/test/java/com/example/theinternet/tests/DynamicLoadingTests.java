package com.example.theinternet.tests;

import com.example.theinternet.pages.DynamicLoadingPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Dynamic Content")
@Feature("Dynamic Loading")
public class DynamicLoadingTests extends BaseTest {
    @Test(description = "Hidden element is rendered after Start is clicked")
    @Severity(SeverityLevel.NORMAL)
    @Story("Explicit wait for asynchronously loaded content")
    @Description("Clicks Start and uses an explicit wait (no Thread.sleep) until 'Hello World!' is visible.")
    public void hiddenElementAppearsAfterLoading() {
        String text = new DynamicLoadingPage(driver).open().clickStart().waitForFinishText();
        Assert.assertEquals(text, "Hello World!", "Dynamically loaded text");
    }
}
