package com.bluma.automation.stepdefinitions;

import com.bluma.automation.config.ConfigReader;
import com.bluma.automation.pages.HomePage;
import com.bluma.automation.pages.LoginPage;
import com.bluma.automation.reports.ReportManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class LoginSteps {

    private final ConfigReader configReader = ConfigReader.getInstance();

    @Given("the user is on the login screen")
    public void theUserIsOnTheLoginScreen() {
        LoginPage loginPage = new LoginPage();
        loginPage.waitForLoginScreen();
        Assertions.assertTrue(loginPage.isLoginScreenDisplayed(), "The login screen should be visible.");
    }

    @Given("the user is logged in with valid credentials")
    public void theUserIsLoggedInWithValidCredentials() {
        ReportManager.logInfo("Logging in with configured valid credentials.");
        LoginPage loginPage = new LoginPage();
        HomePage homePage = new HomePage();

        loginPage.login(configReader.getString("testEmail"), configReader.getString("testPassword"));
        Assertions.assertTrue(homePage.isHomeScreenDisplayed(), "The home screen should be displayed after login.");
    }

    @When("the user logs in with email {string} and password {string}")
    public void theUserLogsInWithEmailAndPassword(String email, String password) {
        ReportManager.logInfo("Submitting login request for email: " + email);
        new LoginPage().login(email, password);
    }

    @Then("the home screen is displayed")
    public void theHomeScreenIsDisplayed() {
        Assertions.assertTrue(new HomePage().isHomeScreenDisplayed(), "The home screen should be displayed.");
    }

    @Then("the welcome banner is visible on the home screen")
    public void theWelcomeBannerIsVisibleOnTheHomeScreen() {
        Assertions.assertTrue(new HomePage().isWelcomeBannerVisible(), "The welcome banner should be visible.");
    }

    @Then("an authentication error message {string} is displayed")
    public void anAuthenticationErrorMessageIsDisplayed(String expectedMessage) {
        String actualMessage = new LoginPage().getAuthenticationErrorMessage();
        Assertions.assertTrue(actualMessage.contains(expectedMessage),
                "Expected the authentication error to contain: " + expectedMessage + " but was: " + actualMessage);
    }
}
