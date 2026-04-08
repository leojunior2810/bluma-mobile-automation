package com.bluma.automation.stepdefinitions;

import com.bluma.automation.config.ConfigReader;
import com.bluma.automation.pages.HomePage;
import com.bluma.automation.pages.LoginPage;
import com.bluma.automation.reports.ReportManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class LoginSteps {

    private final ConfigReader configReader = ConfigReader.getInstance();

    private LoginPage loginPage() {
        return new LoginPage();
    }

    @When("the user logs in with the configured valid credentials")
    public void theUserLogsInWithTheConfiguredValidCredentials() {
        ReportManager.logInfo("Submitting login request with the configured real credentials.");
        loginPage().login(configReader.getString("testEmail"), configReader.getString("testPassword"));
    }

    @Then("the authenticated home screen is displayed")
    public void theAuthenticatedHomeScreenIsDisplayed() {
        HomePage homePage = new HomePage();
        homePage.waitForHomeScreen();
        Assertions.assertTrue(homePage.isHomeScreenDisplayed(),
                "The authenticated home screen should be displayed after the login is submitted.");
    }

    @Then("the home catalog and navigation tabs are available")
    public void theHomeCatalogAndNavigationTabsAreAvailable() {
        HomePage homePage = new HomePage();
        Assertions.assertTrue(homePage.isCatalogReady(),
                "The home catalog should be ready after the login flow finishes.");
        Assertions.assertTrue(homePage.isHomeNavigationAvailable(),
                "The main home navigation tabs should be available after login.");
    }
}
