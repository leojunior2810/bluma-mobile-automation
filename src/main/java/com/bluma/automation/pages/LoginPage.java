package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import com.bluma.automation.config.ConfigReader;
import com.bluma.automation.reports.ReportManager;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.appmanagement.ApplicationState;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

public class LoginPage extends BasePage {

    private final By landingEnterButton = AppiumBy.accessibilityId("Entrar");
    private final By landingRegisterButton = AppiumBy.accessibilityId("Cadastrar");
    private final By preLoginEnterButton = AppiumBy.accessibilityId("Entrar");
    private final By preLoginGoogleButton = AppiumBy.accessibilityId("Continuar com o Google");
    private final By emailInput = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(0)"
    );
    private final By passwordInput = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(1)"
    );
    private final By loginButton = AppiumBy.accessibilityId("Entrar");
    private final By forgotPasswordButton = AppiumBy.accessibilityId("Esqueci minha senha");
    private final By emailLabel = exactText("Email");
    private final By passwordLabel = exactText("Senha");
    // Placeholder until the post-submit authentication error is mapped on the real app.
    private final By loginErrorMessage = By.xpath(
            "//*[contains(@text,'invál') or contains(@text,'inval') or contains(@text,'incorret') or contains(@text,'erro')]"
    );
    private static final double[][] HOME_COMPONENT_TAP_POINTS = {
            {0.50, 0.38},
            {0.50, 0.52},
            {0.50, 0.66}
    };

    public void openLoginForm() {
        ensureBlumaAppIsInForeground();

        if (isLoginScreenDisplayed()) {
            ReportManager.logInfo("The Bluma credential login form is already visible.");
            return;
        }

        if (!isAuthenticationEntryVisible()) {
            surfaceAuthenticationEntryFromHome();
        }

        if (isLoginScreenDisplayed()) {
            return;
        }

        if (isLandingScreenDisplayed()) {
            ReportManager.logInfo("Opening the first authentication entry point from the app home flow.");
            click(landingEnterButton);
            waitForSecondaryAuthenticationState();
        }

        if (isPreLoginScreenDisplayed()) {
            ReportManager.logInfo("Opening the credential login form from the pre-login screen.");
            click(preLoginEnterButton);
            waitForLoginScreen();
            return;
        }

        if (isLoginScreenDisplayed()) {
            return;
        }

        throw new IllegalStateException("The app is not on a recognized Bluma authentication screen.");
    }

    public void waitForPreLoginScreen() {
        waitForVisibility(preLoginEnterButton);
        waitForVisibility(preLoginGoogleButton);
    }

    public void waitForLoginScreen() {
        waitForVisibility(emailLabel);
        waitForVisibility(passwordLabel);
        waitForVisibility(emailInput);
        waitForVisibility(passwordInput);
        waitForVisibility(loginButton);
        waitForVisibility(forgotPasswordButton);
    }

    public boolean isLoginScreenDisplayed() {
        return isPresent(emailLabel)
                && isPresent(passwordLabel)
                && isPresent(forgotPasswordButton)
                && isPresent(emailInput)
                && isPresent(passwordInput)
                && isPresent(loginButton);
    }

    public boolean isLandingScreenDisplayed() {
        return isPresent(landingRegisterButton) && isPresent(landingEnterButton) && !isPresent(preLoginGoogleButton);
    }

    public boolean isPreLoginScreenDisplayed() {
        return isPresent(preLoginGoogleButton) && !isPresent(forgotPasswordButton);
    }

    public boolean areCredentialFieldsDisplayed() {
        return isPresent(emailLabel) && isPresent(passwordLabel)
                && isPresent(emailInput) && isPresent(passwordInput);
    }

    public boolean isPrimaryLoginActionAvailable() {
        return isPresent(loginButton);
    }

    public boolean isForgotPasswordAvailable() {
        return isPresent(forgotPasswordButton);
    }

    public void login(String email, String password) {
        openLoginForm();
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

    public void tapForgotPassword() {
        click(forgotPasswordButton);
    }

    public String getAuthenticationErrorMessage() {
        return getText(loginErrorMessage);
    }

    private boolean isAuthenticationEntryVisible() {
        return isLandingScreenDisplayed() || isPreLoginScreenDisplayed() || isLoginScreenDisplayed();
    }

    private void surfaceAuthenticationEntryFromHome() {
        ReportManager.logInfo("The app opened on the home screen. Tapping a home component to reveal the first Entrar button.");

        for (double[] tapPoint : HOME_COMPONENT_TAP_POINTS) {
            tapByScreenPercentage(tapPoint[0], tapPoint[1]);

            if (waitForAuthenticationState()) {
                return;
            }
        }

        throw new IllegalStateException("The app did not surface the authentication entry points from the home screen.");
    }

    private boolean waitForAuthenticationState() {
        try {
            waitUtils.waitUntil(driver -> isAuthenticationEntryVisible() ? Boolean.TRUE : null);
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    private void waitForSecondaryAuthenticationState() {
        waitUtils.waitUntil(driver -> isPreLoginScreenDisplayed() || isLoginScreenDisplayed() ? Boolean.TRUE : null);
    }

    private void ensureBlumaAppIsInForeground() {
        if (!(driver instanceof InteractsWithApps appInteractor)) {
            return;
        }

        String appPackage = ConfigReader.getInstance().getString("appPackage");
        ApplicationState currentState = appInteractor.queryAppState(appPackage);

        if (currentState == ApplicationState.RUNNING_IN_FOREGROUND) {
            return;
        }

        ReportManager.logInfo("Bringing the Bluma app back to the foreground before starting the login flow.");
        appInteractor.activateApp(appPackage);
        waitUtils.waitUntil(driver -> appInteractor.queryAppState(appPackage) == ApplicationState.RUNNING_IN_FOREGROUND
                ? Boolean.TRUE : null);
    }
}
