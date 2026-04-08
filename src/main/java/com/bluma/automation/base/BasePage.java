package com.bluma.automation.base;

import com.bluma.automation.driver.DriverManager;
import com.bluma.automation.utils.MobileActions;
import com.bluma.automation.utils.WaitUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

    protected final AppiumDriver driver;
    protected final WaitUtils waitUtils;
    protected final MobileActions mobileActions;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.waitUtils = new WaitUtils(driver);
        this.mobileActions = new MobileActions(driver, waitUtils);
    }

    protected void click(By locator) {
        mobileActions.click(locator);
    }

    protected void sendKeys(By locator, String value) {
        mobileActions.type(locator, value);
    }

    protected String getText(By locator) {
        return mobileActions.getText(locator);
    }

    protected boolean isDisplayed(By locator) {
        return mobileActions.isDisplayed(locator);
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected WebElement waitForVisibility(By locator) {
        return waitUtils.waitForVisibility(locator);
    }

    protected void scrollToText(String text) {
        mobileActions.scrollToText(text);
    }

    protected void hideKeyboardIfVisible() {
        mobileActions.hideKeyboardIfVisible();
    }

    protected void tapByScreenPercentage(double xPercentage, double yPercentage) {
        mobileActions.tapByScreenPercentage(xPercentage, yPercentage);
    }

    protected By exactText(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + text + "\")");
    }

    protected By textContains(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + text + "\")");
    }
}
