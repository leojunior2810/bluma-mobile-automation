package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class ProfessionalSelectionPage extends BasePage {

    // Placeholder locators: replace these accessibility ids with the real Bluma professional selection locators.
    private final By professionalList = AppiumBy.accessibilityId("PROFESSIONAL_LIST");
    private final By continueButton = AppiumBy.accessibilityId("PROFESSIONAL_SELECTION_CONTINUE_BUTTON");

    public boolean isProfessionalSelectionDisplayed() {
        return isDisplayed(professionalList);
    }

    public void selectProfessional(String professionalName) {
        waitForVisibility(professionalList);

        try {
            scrollToText(professionalName);
        } catch (Exception ignored) {
        }

        click(professionalCard(professionalName));
        click(continueButton);
    }

    private By professionalCard(String professionalName) {
        return textContains(professionalName);
    }
}
