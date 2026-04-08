package com.bluma.automation.reports;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collection;

public final class ReportManager {

    private static final ThreadLocal<ExtentTest> CURRENT_SCENARIO = new ThreadLocal<>();

    private ReportManager() {
    }

    public static void startScenario(String scenarioName, Collection<String> tags) {
        ExtentTest extentTest = ExtentManager.getInstance().createTest(scenarioName);
        tags.forEach(extentTest::assignCategory);
        CURRENT_SCENARIO.set(extentTest);
    }

    public static boolean hasActiveScenario() {
        return CURRENT_SCENARIO.get() != null;
    }

    public static void logInfo(String message) {
        getScenarioTest().info(message);
    }

    public static void markPass(String message) {
        getScenarioTest().pass(message);
    }

    public static void markFail(String message) {
        getScenarioTest().fail(message);
    }

    public static void attachScreenshot(String screenshotPath) {
        getScenarioTest().info("Failure screenshot",
                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
    }

    public static void flush() {
        ExtentManager.getInstance().flush();
    }

    public static void unload() {
        CURRENT_SCENARIO.remove();
    }

    private static ExtentTest getScenarioTest() {
        ExtentTest extentTest = CURRENT_SCENARIO.get();

        if (extentTest == null) {
            throw new IllegalStateException("Extent test was not initialized for the current scenario.");
        }

        return extentTest;
    }
}
