package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    // Placeholder locators: replace these accessibility ids with the real Bluma login locators.
    private final By emailInput = AppiumBy.accessibilityId("LOGIN_EMAIL_INPUT");
    private final By passwordInput = AppiumBy.accessibilityId("LOGIN_PASSWORD_INPUT");
    private final By loginButton = AppiumBy.accessibilityId("LOGIN_BUTTON");
    private final By loginErrorMessage = AppiumBy.accessibilityId("LOGIN_ERROR_MESSAGE");

    public void waitForLoginScreen() {
        waitForVisibility(emailInput);
        waitForVisibility(loginButton);
    }

    public boolean isLoginScreenDisplayed() {
        return isDisplayed(emailInput) && isDisplayed(loginButton);
    }

    public void login(String email, String password) {
        waitForLoginScreen();
        enterEmail(email);
        enterPassword(password);
        tapLogin();
    }

    public void enterEmail(String email) {
        sendKeys(emailInput, email);
    }

    public void enterPassword(String password) {
        sendKeys(passwordInput, password);
        hideKeyboardIfVisible();
    }

    public void tapLogin() {
        click(loginButton);
    }

    public String getAuthenticationErrorMessage() {
        return getText(loginErrorMessage);
    }
}
