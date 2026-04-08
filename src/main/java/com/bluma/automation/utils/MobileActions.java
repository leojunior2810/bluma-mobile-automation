package com.bluma.automation.utils;

import com.bluma.automation.config.ConfigReader;
import com.bluma.automation.config.PlatformType;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

public class MobileActions {

    private final AppiumDriver driver;
    private final WaitUtils waitUtils;

    public MobileActions(AppiumDriver driver, WaitUtils waitUtils) {
        this.driver = driver;
        this.waitUtils = waitUtils;
    }

    public void click(By locator) {
        waitUtils.waitForClickability(locator).click();
    }

    public void type(By locator, String value) {
        WebElement element = waitUtils.waitForVisibility(locator);
        element.click();
        element.clear();
        element.sendKeys(value);
    }

    public String getText(By locator) {
        return waitUtils.waitForVisibility(locator).getText().trim();
    }

    public boolean isDisplayed(By locator) {
        try {
            return waitUtils.waitForVisibility(locator).isDisplayed();
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public void hideKeyboardIfVisible() {
        try {
            driver.executeScript("mobile: hideKeyboard");
        } catch (WebDriverException ignored) {
        }
    }

    public void scrollToText(String text) {
        PlatformType platformType = PlatformType.from(ConfigReader.getInstance().getString("platformName"));

        if (platformType != PlatformType.ANDROID) {
            throw new UnsupportedOperationException("Text scrolling helper is currently implemented for Android only.");
        }

        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().textContains(\""
                        + text + "\"))"
        ));
    }

    public void tapByCoordinates(int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tapSequence = new Sequence(finger, 1);

        tapSequence.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tapSequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tapSequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(List.of(tapSequence));
    }

    public void tapByScreenPercentage(double xPercentage, double yPercentage) {
        Dimension screenSize = driver.manage().window().getSize();
        int x = (int) Math.round(screenSize.getWidth() * xPercentage);
        int y = (int) Math.round(screenSize.getHeight() * yPercentage);
        tapByCoordinates(x, y);
    }
}
