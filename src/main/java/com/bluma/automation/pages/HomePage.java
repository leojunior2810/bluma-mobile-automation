package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class HomePage extends BasePage {

    // Placeholder locators: replace these accessibility ids with the real Bluma home locators.
    private final By welcomeBanner = AppiumBy.accessibilityId("HOME_WELCOME_BANNER");
    private final By serviceSearchInput = AppiumBy.accessibilityId("SERVICE_SEARCH_INPUT");
    private final By serviceSearchButton = AppiumBy.accessibilityId("SERVICE_SEARCH_BUTTON");
    private final By bookingHistoryTab = AppiumBy.accessibilityId("BOOKING_HISTORY_TAB");

    public boolean isHomeScreenDisplayed() {
        return isDisplayed(welcomeBanner) && isDisplayed(serviceSearchInput);
    }

    public boolean isWelcomeBannerVisible() {
        return isDisplayed(welcomeBanner);
    }

    public void searchForService(String serviceName) {
        waitForVisibility(serviceSearchInput);
        sendKeys(serviceSearchInput, serviceName);
        hideKeyboardIfVisible();
        click(serviceSearchButton);
    }

    public void openBookingHistory() {
        click(bookingHistoryTab);
    }
}
