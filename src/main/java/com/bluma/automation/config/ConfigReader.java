package com.bluma.automation.config;

import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

public final class ConfigReader {

    private static final String CONFIG_FILE = "config/config.properties";
    private static final String LOCAL_CONFIG_FILE = "config/config.local.properties";
    private final Properties properties;

    private ConfigReader() {
        this.properties = PropertiesLoader.load(CONFIG_FILE);
        this.properties.putAll(PropertiesLoader.loadOptional(LOCAL_CONFIG_FILE));
    }

    private static class Holder {
        private static final ConfigReader INSTANCE = new ConfigReader();
    }

    public static ConfigReader getInstance() {
        return Holder.INSTANCE;
    }

    public String getString(String key) {
        return getOptional(key)
                .orElseThrow(() -> new IllegalStateException("Missing required configuration key: " + key));
    }

    public Optional<String> getOptional(String key) {
        String systemOverride = System.getProperty(key);
        if (isUsable(systemOverride)) {
            return Optional.of(systemOverride.trim());
        }

        String environmentOverride = System.getenv(toEnvironmentKey(key));
        if (isUsable(environmentOverride)) {
            return Optional.of(environmentOverride.trim());
        }

        String value = properties.getProperty(key);
        return isUsable(value) ? Optional.of(value.trim()) : Optional.empty();
    }

    public int getInt(String key) {
        return getOptional(key)
                .map(this::parseInteger)
                .orElseThrow(() -> new IllegalStateException("Missing required integer configuration key: " + key));
    }

    public int getInt(String key, int defaultValue) {
        return getOptional(key)
                .map(this::parseInteger)
                .orElse(defaultValue);
    }

    public long getLong(String key, long defaultValue) {
        return getOptional(key)
                .map(this::parseLong)
                .orElse(defaultValue);
    }

    public boolean getBoolean(String key) {
        return getOptional(key)
                .map(Boolean::parseBoolean)
                .orElseThrow(() -> new IllegalStateException("Missing required boolean configuration key: " + key));
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return getOptional(key)
                .map(Boolean::parseBoolean)
                .orElse(defaultValue);
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Configuration value is not a valid integer: " + value, exception);
        }
    }

    private long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Configuration value is not a valid long: " + value, exception);
        }
    }

    private boolean isUsable(String value) {
        return value != null && !value.isBlank();
    }

    private String toEnvironmentKey(String key) {
        String snakeCase = key.replaceAll("([a-z0-9])([A-Z])", "$1_$2");
        return snakeCase.replace('.', '_').toUpperCase(Locale.ROOT);
    }
}
