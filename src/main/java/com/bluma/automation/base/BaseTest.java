package com.bluma.automation.base;

import com.bluma.automation.driver.DriverManager;

public abstract class BaseTest {

    protected void initializeDriverSession() {
        DriverManager.initializeDriver();
    }

    protected void closeDriverSession() {
        DriverManager.quitDriver();
    }
}
