package com.bluma.automation.config;

import java.util.Locale;

public enum PlatformType {
    ANDROID,
    IOS;

    public static PlatformType from(String value) {
        try {
            return PlatformType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Unsupported platform configured: " + value, exception);
        }
    }
}
