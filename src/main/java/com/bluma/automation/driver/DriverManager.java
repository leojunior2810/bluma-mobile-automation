package com.bluma.automation.driver;

import com.bluma.automation.config.ConfigReader;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;

public final class DriverManager {

    private static final ThreadLocal<AppiumDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void initializeDriver() {
        if (DRIVER.get() != null) {
            return;
        }

        AppiumDriver appiumDriver = DriverFactory.createDriver();
        appiumDriver.manage()
                .timeouts()
                .implicitlyWait(Duration.ofSeconds(ConfigReader.getInstance().getInt("implicitWait")));
        DRIVER.set(appiumDriver);
    }

    public static AppiumDriver getDriver() {
        AppiumDriver appiumDriver = DRIVER.get();

        if (appiumDriver == null) {
            throw new IllegalStateException("Driver has not been initialized for the current thread.");
        }

        return appiumDriver;
    }

    public static void quitDriver() {
        AppiumDriver appiumDriver = DRIVER.get();

        if (appiumDriver != null) {
            appiumDriver.quit();
            DRIVER.remove();
        }
    }
}
