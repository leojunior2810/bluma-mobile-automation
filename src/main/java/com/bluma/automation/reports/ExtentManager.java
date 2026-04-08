package com.bluma.automation.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.bluma.automation.config.ConfigReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ExtentManager {

    private static final Path REPORT_PATH = Paths.get("target", "reports", "extent-report.html");
    private static ExtentReports extentReports;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            extentReports = createExtentReports();
        }
        return extentReports;
    }

    public static Path getReportPath() {
        return REPORT_PATH.toAbsolutePath();
    }

    private static ExtentReports createExtentReports() {
        try {
            Files.createDirectories(REPORT_PATH.getParent());
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to create report directory.", exception);
        }

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(REPORT_PATH.toString());
        sparkReporter.config().setDocumentTitle("Bluma Mobile Automation Report");
        sparkReporter.config().setReportName("Bluma App Test Execution");
        sparkReporter.config().setTheme(Theme.STANDARD);

        ConfigReader configReader = ConfigReader.getInstance();
        ExtentReports reports = new ExtentReports();
        reports.attachReporter(sparkReporter);
        reports.setSystemInfo("Platform", configReader.getString("platformName"));
        reports.setSystemInfo("Device", configReader.getString("deviceName"));
        reports.setSystemInfo("Automation", configReader.getString("automationName"));
        return reports;
    }
}
