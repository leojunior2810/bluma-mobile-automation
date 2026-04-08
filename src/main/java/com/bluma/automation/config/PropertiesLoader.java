package com.bluma.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public final class PropertiesLoader {

    private PropertiesLoader() {
    }

    public static Properties load(String classpathLocation) {
        Properties properties = new Properties();

        try (InputStream inputStream = PropertiesLoader.class.getClassLoader().getResourceAsStream(classpathLocation)) {
            if (inputStream == null) {
                throw new IllegalStateException("Property file was not found on the classpath: " + classpathLocation);
            }

            properties.load(inputStream);
            return properties;
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to load property file: " + classpathLocation, exception);
        }
    }

    public static Properties loadOptional(String classpathLocation) {
        Properties properties = new Properties();

        try (InputStream inputStream = PropertiesLoader.class.getClassLoader().getResourceAsStream(classpathLocation)) {
            if (inputStream == null) {
                return properties;
            }

            properties.load(inputStream);
            return properties;
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to load property file: " + classpathLocation, exception);
        }
    }
}
