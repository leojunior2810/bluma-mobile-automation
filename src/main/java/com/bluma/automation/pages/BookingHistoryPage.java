package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class BookingHistoryPage extends BasePage {

    // Placeholder locators: replace these accessibility ids with the real Bluma booking history locators.
    private final By bookingHistoryList = AppiumBy.accessibilityId("BOOKING_HISTORY_LIST");
    private final By latestBookingCard = AppiumBy.accessibilityId("LATEST_BOOKING_CARD");
    private final By cancelBookingButton = AppiumBy.accessibilityId("CANCEL_BOOKING_BUTTON");
    private final By confirmCancellationButton = AppiumBy.accessibilityId("CONFIRM_CANCELLATION_BUTTON");
    private final By bookingStatusLabel = AppiumBy.accessibilityId("BOOKING_STATUS_LABEL");

    public boolean isBookingHistoryDisplayed() {
        return isDisplayed(bookingHistoryList);
    }

    public boolean hasBookingForService(String serviceName) {
        waitForVisibility(bookingHistoryList);

        try {
            scrollToText(serviceName);
        } catch (Exception ignored) {
        }

        return isDisplayed(serviceNameLabel(serviceName));
    }

    public void openLatestBooking() {
        click(latestBookingCard);
    }

    public void cancelLatestBooking() {
        click(cancelBookingButton);
        click(confirmCancellationButton);
    }

    public String getLatestBookingStatus() {
        return getText(bookingStatusLabel);
    }

    private By serviceNameLabel(String serviceName) {
        return textContains(serviceName);
    }
}
