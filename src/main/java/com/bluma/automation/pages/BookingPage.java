package com.bluma.automation.pages;

import com.bluma.automation.base.BasePage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

public class BookingPage extends BasePage {

    // Placeholder locators: replace these accessibility ids with the real Bluma booking locators.
    private final By bookingDateField = AppiumBy.accessibilityId("BOOKING_DATE_FIELD");
    private final By bookingTimeField = AppiumBy.accessibilityId("BOOKING_TIME_FIELD");
    private final By bookingDateConfirmButton = AppiumBy.accessibilityId("BOOKING_DATE_CONFIRM_BUTTON");
    private final By bookingTimeConfirmButton = AppiumBy.accessibilityId("BOOKING_TIME_CONFIRM_BUTTON");
    private final By bookingConfirmButton = AppiumBy.accessibilityId("BOOKING_CONFIRM_BUTTON");
    private final By bookingConfirmationMessage = AppiumBy.accessibilityId("BOOKING_CONFIRMATION_MESSAGE");

    public boolean isBookingScreenDisplayed() {
        return isDisplayed(bookingDateField) && isDisplayed(bookingConfirmButton);
    }

    public void scheduleAppointment(String date, String time) {
        chooseDate(date);
        chooseTime(time);
    }

    public void chooseDate(String date) {
        click(bookingDateField);
        click(exactText(date));
        click(bookingDateConfirmButton);
    }

    public void chooseTime(String time) {
        click(bookingTimeField);

        try {
            scrollToText(time);
        } catch (Exception ignored) {
        }

        click(exactText(time));
        click(bookingTimeConfirmButton);
    }

    public void confirmBooking() {
        click(bookingConfirmButton);
    }

    public boolean isBookingConfirmationDisplayed() {
        return isDisplayed(bookingConfirmationMessage);
    }

    public String getBookingConfirmationMessage() {
        return getText(bookingConfirmationMessage);
    }
}
