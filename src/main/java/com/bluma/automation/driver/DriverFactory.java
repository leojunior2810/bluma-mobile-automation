package com.bluma.automation.driver;

import com.bluma.automation.config.ConfigReader;
import com.bluma.automation.config.PlatformType;
import com.bluma.automation.config.PropertiesLoader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.remote.options.BaseOptions;
import java.io.IOException;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;
import org.openqa.selenium.SessionNotCreatedException;

public final class DriverFactory {

    private static final ConfigReader CONFIG = ConfigReader.getInstance();

    private DriverFactory() {
    }

    public static AppiumDriver createDriver() {
        PlatformType platformType = PlatformType.from(CONFIG.getString("platformName"));
        URL appiumServerUrl = buildServerUrl();
        verifyAppiumServerAvailability(appiumServerUrl);

        return switch (platformType) {
            case ANDROID -> createAndroidDriver(appiumServerUrl);
            case IOS -> createIOSDriver(appiumServerUrl);
        };
    }

    private static AppiumDriver createAndroidDriver(URL appiumServerUrl) {
        try {
            UiAutomator2Options options = new UiAutomator2Options();
            Optional<String> appPath = resolveAppPath();
            options.setPlatformName(PlatformType.ANDROID.name());
            options.setDeviceName(CONFIG.getString("deviceName"));
            CONFIG.getOptional("platformVersion").ifPresent(options::setPlatformVersion);
            CONFIG.getOptional("automationName").ifPresent(options::setAutomationName);
            CONFIG.getOptional("udid").ifPresent(options::setUdid);
            appPath.ifPresent(options::setApp);

            if (appPath.isEmpty()) {
                CONFIG.getOptional("appPackage").ifPresent(options::setAppPackage);
                CONFIG.getOptional("appActivity").ifPresent(options::setAppActivity);
            }

            options.setCapability("noReset", CONFIG.getBoolean("noReset"));
            options.setCapability("fullReset", CONFIG.getBoolean("fullReset"));
            applyAdditionalCapabilities(options, PropertiesLoader.load("capabilities/android.properties"));
            return new AndroidDriver(appiumServerUrl, options);
        } catch (SessionNotCreatedException exception) {
            throw enrichSessionCreationException(exception);
        }
    }

    private static AppiumDriver createIOSDriver(URL appiumServerUrl) {
        try {
            XCUITestOptions options = new XCUITestOptions();
            options.setPlatformName(PlatformType.IOS.name());
            options.setDeviceName(CONFIG.getString("deviceName"));
            CONFIG.getOptional("platformVersion").ifPresent(options::setPlatformVersion);
            CONFIG.getOptional("automationName").ifPresent(options::setAutomationName);
            CONFIG.getOptional("udid").ifPresent(options::setUdid);
            resolveAppPath().ifPresent(options::setApp);
            CONFIG.getOptional("bundleId").ifPresent(options::setBundleId);
            options.setCapability("noReset", CONFIG.getBoolean("noReset"));
            options.setCapability("fullReset", CONFIG.getBoolean("fullReset"));
            applyAdditionalCapabilities(options, PropertiesLoader.load("capabilities/ios.properties"));
            return new IOSDriver(appiumServerUrl, options);
        } catch (SessionNotCreatedException exception) {
            throw enrichSessionCreationException(exception);
        }
    }

    private static URL buildServerUrl() {
        try {
            return URI.create(CONFIG.getString("appiumServerURL")).toURL();
        } catch (MalformedURLException exception) {
            throw new IllegalStateException("Invalid Appium server URL configured.", exception);
        }
    }

    private static void verifyAppiumServerAvailability(URL appiumServerUrl) {
        HttpURLConnection connection = null;

        try {
            URL statusUrl = buildStatusUrl(appiumServerUrl);
            connection = (HttpURLConnection) statusUrl.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.connect();

            int responseCode = connection.getResponseCode();
            if (responseCode < 200 || responseCode >= 500) {
                throw new IllegalStateException("Appium server responded unexpectedly at "
                        + statusUrl + " with HTTP status " + responseCode + ".");
            }
        } catch (ConnectException exception) {
            throw new IllegalStateException("Could not connect to the Appium server at " + appiumServerUrl
                    + ". Start Appium and confirm the configured URL is correct.", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to validate the Appium server at " + appiumServerUrl
                    + ". Check whether Appium is running and reachable.", exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static URL buildStatusUrl(URL appiumServerUrl) throws MalformedURLException {
        String normalizedUrl = appiumServerUrl.toString().replaceAll("/+$", "");
        return URI.create(normalizedUrl + "/status").toURL();
    }

    private static Optional<String> resolveAppPath() {
        return CONFIG.getOptional("appPath")
                .map(DriverFactory::toExistingAbsolutePath)
                .or(() -> discoverSingleAppBinary("src/test/resources/apps"));
    }

    private static void applyAdditionalCapabilities(BaseOptions<?> options, Properties capabilityProperties) {
        capabilityProperties.forEach((key, value) -> options.setCapability(
                String.valueOf(key),
                toCapabilityValue(String.valueOf(value))
        ));
    }

    private static String toExistingAbsolutePath(String configuredPath) {
        Path path = Paths.get(configuredPath).normalize();

        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path).normalize();
        }

        if (!Files.exists(path)) {
            throw new IllegalStateException("The configured appPath does not exist: " + path);
        }

        return path.toAbsolutePath().toString();
    }

    private static Optional<String> discoverSingleAppBinary(String appsDirectory) {
        Path directoryPath = Paths.get(System.getProperty("user.dir")).resolve(appsDirectory).normalize();

        if (!Files.isDirectory(directoryPath)) {
            return Optional.empty();
        }

        try (Stream<Path> pathStream = Files.list(directoryPath)) {
            return pathStream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".apk"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .map(path -> path.toAbsolutePath().toString())
                    .findFirst();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to inspect the apps directory: " + directoryPath, exception);
        }
    }

    private static IllegalStateException enrichSessionCreationException(SessionNotCreatedException exception) {
        String message = exception.getMessage();

        if (message != null && message.contains("Could not find a driver for automationName 'UiAutomator2'")) {
            return new IllegalStateException("Appium is running, but the UiAutomator2 driver is not installed. "
                    + "Run 'appium driver install uiautomator2' and restart the Appium server.", exception);
        }

        if (message != null && (message.contains("ANDROID_HOME") || message.contains("ANDROID_SDK_ROOT"))) {
            return new IllegalStateException("Appium could not find the Android SDK. Export ANDROID_HOME and "
                    + "ANDROID_SDK_ROOT, add platform-tools and emulator to PATH, then restart Appium.", exception);
        }

        if (message != null && message.contains("Unable to find an active device or emulator with OS")) {
            return new IllegalStateException("The configured platformVersion does not match the connected device or "
                    + "emulator. Update config.properties to the real Android version, or leave platformVersion blank "
                    + "to allow Appium to use the available device.", exception);
        }

        return new IllegalStateException("Appium could not create a mobile session. Review the configured "
                + "capabilities, connected device, installed drivers, and Appium server logs.", exception);
    }

    private static Object toCapabilityValue(String value) {
        String normalizedValue = value.trim();

        if ("true".equalsIgnoreCase(normalizedValue) || "false".equalsIgnoreCase(normalizedValue)) {
            return Boolean.parseBoolean(normalizedValue);
        }

        if (normalizedValue.matches("^-?\\d+$")) {
            try {
                return Integer.parseInt(normalizedValue);
            } catch (NumberFormatException ignored) {
                return Long.parseLong(normalizedValue);
            }
        }

        return normalizedValue;
    }
}
