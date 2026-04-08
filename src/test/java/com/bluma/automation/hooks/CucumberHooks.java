package com.bluma.automation.hooks;

import com.bluma.automation.base.BaseTest;
import com.bluma.automation.driver.DriverManager;
import com.bluma.automation.reports.ReportManager;
import com.bluma.automation.utils.ScreenshotUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.LocksDevice;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class CucumberHooks extends BaseTest {

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        ReportManager.startScenario(scenario.getName(), scenario.getSourceTagNames());
        ReportManager.logInfo("Starting scenario: " + scenario.getName());
        initializeDriverSession();
        unlockDeviceIfNeeded();
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        AppiumDriver driver = getInitializedDriver();

        try {
            if (!ReportManager.hasActiveScenario()) {
                return;
            }

            if (scenario.isFailed()) {
                ReportManager.markFail("Scenario failed: " + scenario.getName());

                if (driver != null) {
                    scenario.attach(ScreenshotUtils.takeScreenshotAsBytes(driver), "image/png", scenario.getName());
                    String screenshotPath = ScreenshotUtils.saveScreenshot(driver, scenario.getName());
                    ReportManager.attachScreenshot(screenshotPath);
                }
            } else {
                ReportManager.markPass("Scenario passed: " + scenario.getName());
            }
        } finally {
            if (ReportManager.hasActiveScenario()) {
                ReportManager.flush();
                ReportManager.unload();
            }
            closeDriverSession();
        }
    }

    private AppiumDriver getInitializedDriver() {
        try {
            return DriverManager.getDriver();
        } catch (IllegalStateException exception) {
            return null;
        }
    }

    private void unlockDeviceIfNeeded() {
        AppiumDriver driver = getInitializedDriver();

        if (driver instanceof LocksDevice locksDevice && locksDevice.isDeviceLocked()) {
            ReportManager.logInfo("Unlocking the device before the scenario starts.");
            locksDevice.unlockDevice();
        }
    }
}
