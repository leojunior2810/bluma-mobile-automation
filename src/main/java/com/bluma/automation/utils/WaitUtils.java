package com.bluma.automation.utils;

import com.bluma.automation.config.ConfigReader;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WaitUtils {

    private final AppiumDriver driver;
    private final Duration timeout;
    private final Duration pollingInterval;

    public WaitUtils(AppiumDriver driver) {
        ConfigReader configReader = ConfigReader.getInstance();
        this.driver = driver;
        this.timeout = Duration.ofSeconds(configReader.getInt("explicitWait"));
        this.pollingInterval = Duration.ofMillis(configReader.getLong("pollingInterval", 500));
    }

    public WebElement waitForVisibility(By locator) {
        return buildWebDriverWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForPresence(By locator) {
        return buildWebDriverWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public WebElement waitForClickability(By locator) {
        return buildWebDriverWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public boolean waitForInvisibility(By locator) {
        return buildWebDriverWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForTextToBePresent(By locator, String text) {
        return buildWebDriverWait().until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public <T> T waitUntil(Function<? super AppiumDriver, T> condition) {
        return buildFluentWait().until(condition);
    }

    public boolean isVisible(By locator) {
        try {
            waitForVisibility(locator);
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    private WebDriverWait buildWebDriverWait() {
        WebDriverWait wait = new WebDriverWait(driver, timeout);
        wait.pollingEvery(pollingInterval);
        wait.ignoreAll(List.of(NoSuchElementException.class, StaleElementReferenceException.class));
        return wait;
    }

    private FluentWait<AppiumDriver> buildFluentWait() {
        return new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(pollingInterval)
                .ignoreAll(List.of(NoSuchElementException.class, StaleElementReferenceException.class));
    }
}
