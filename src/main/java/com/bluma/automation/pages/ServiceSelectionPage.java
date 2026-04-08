package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class ServiceSelectionPage extends BasePage {

    // Placeholder locators: replace these accessibility ids with the real Bluma service selection locators.
    private final By serviceResultsContainer = AppiumBy.accessibilityId("SERVICE_RESULTS_CONTAINER");
    private final By continueButton = AppiumBy.accessibilityId("SERVICE_SELECTION_CONTINUE_BUTTON");

    public boolean isServiceSelectionDisplayed() {
        return isDisplayed(serviceResultsContainer);
    }

    public void selectServiceByName(String serviceName) {
        waitForVisibility(serviceResultsContainer);

        try {
            scrollToText(serviceName);
        } catch (Exception ignored) {
        }

        click(serviceOption(serviceName));
        click(continueButton);
    }

    private By serviceOption(String serviceName) {
        return textContains(serviceName);
    }
}
