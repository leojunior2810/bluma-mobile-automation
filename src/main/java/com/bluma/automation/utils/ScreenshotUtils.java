package com.bluma.automation.utils;

import io.appium.java_client.AppiumDriver;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public final class ScreenshotUtils {

    private static final Path SCREENSHOT_DIRECTORY = Paths.get("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    public static byte[] takeScreenshotAsBytes(AppiumDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static String saveScreenshot(AppiumDriver driver, String scenarioName) {
        try {
            Files.createDirectories(SCREENSHOT_DIRECTORY);
            String fileName = sanitizeFileName(scenarioName) + "_" + LocalDateTime.now().format(TIMESTAMP_FORMATTER) + ".png";
            Path screenshotPath = SCREENSHOT_DIRECTORY.resolve(fileName);
            File sourceFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(sourceFile, screenshotPath.toFile());
            return screenshotPath.toAbsolutePath().toString();
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to save screenshot for scenario: " + scenarioName, exception);
        }
    }

    private static String sanitizeFileName(String value) {
        return value.replaceAll("[^a-zA-Z0-9-_]", "_");
    }
}
