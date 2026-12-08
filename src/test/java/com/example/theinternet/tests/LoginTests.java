package com.example.theinternet.tests;

import com.example.theinternet.pages.HomePage;
import com.example.theinternet.pages.LoginPage;
import com.example.theinternet.pages.SecureAreaPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Authentication")
@Feature("Form Authentication")
public class LoginTests extends BaseTest {
    private static final String USER = "tomsmith";
    private static final String PASSWORD = "SuperSecretPassword!";

    // ---------------------------------------------------------------- PASSED
    @Test(description = "Valid user can log in and log out")
    @Severity(SeverityLevel.CRITICAL)
    @Story("Valid login and logout")
    @Description("Navigates Home -> Form Authentication, logs in with valid credentials, verifies the "
            + "secure area banner, then logs out and verifies the logout banner.")
    public void validLoginAndLogoutShouldSucceed() {
        HomePage home = new HomePage(driver).open();
        Assert.assertEquals(home.getHeading(), "Welcome to the-internet", "Home page heading");

        LoginPage loginPage = home.openFormAuthentication();
        SecureAreaPage secureArea = loginPage.loginAs(USER, PASSWORD);
        Assert.assertEquals(secureArea.getFlashMessage(), "You logged into a secure area!",
                "Secure area banner");
        Assert.assertEquals(secureArea.getHeaderText(), "Secure Area", "Secure area header");

        LoginPage afterLogout = secureArea.logout();
        Assert.assertEquals(afterLogout.getFlashMessage(), "You logged out of the secure area!",
                "Logout banner");
    }

    // ---------------------------------------------------------------- FAILED (product defect)
    @Test(description = "INTENTIONAL FAILURE: wrong expectation for the invalid-password message")
    @Severity(SeverityLevel.NORMAL)
    @Story("Invalid login message")
    @Description("All Selenium actions succeed. The explicit assertEquals deliberately expects the "
            + "'username is invalid' message although the application (correctly) says 'password is "
            + "invalid', producing an AssertionError -> Allure 'Product defects'.")
    public void invalidPasswordMessageMismatchIntentionalFailure() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.loginExpectingError(USER, "definitely-wrong-password");
        Assert.assertEquals(loginPage.getFlashMessage(), "Your username is invalid!",
                "Intentional product defect: expectation does not match the real message");
    }

    // ---------------------------------------------------------------- SKIPPED
    @Test(description = "SKIPPED automatically because its prerequisite test fails",
            dependsOnMethods = "invalidPasswordMessageMismatchIntentionalFailure")
    @Severity(SeverityLevel.MINOR)
    @Story("Invalid login message")
    @Description("Never executes: it depends on the intentionally failing test, so TestNG marks it Skipped.")
    public void loginPageStaysVisibleAfterInvalidLogin() {
        LoginPage loginPage = new LoginPage(driver).open();
        Assert.assertFalse(loginPage.getFlashMessage().isEmpty(), "Expected error flash message");
    }
}
