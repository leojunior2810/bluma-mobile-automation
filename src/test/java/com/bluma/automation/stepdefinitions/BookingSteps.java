package com.bluma.automation.stepdefinitions;

import com.bluma.automation.config.ConfigReader;
import com.bluma.automation.pages.BookingHistoryPage;
import com.bluma.automation.pages.BookingPage;
import com.bluma.automation.pages.HomePage;
import com.bluma.automation.pages.ProfessionalSelectionPage;
import com.bluma.automation.pages.ServiceSelectionPage;
import com.bluma.automation.reports.ReportManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class BookingSteps {

    private final ConfigReader configReader = ConfigReader.getInstance();

    @When("the user searches for the service {string}")
    public void theUserSearchesForTheService(String serviceName) {
        ReportManager.logInfo("Searching for service: " + serviceName);
        HomePage homePage = new HomePage();
        homePage.searchForService(serviceName);
        Assertions.assertTrue(new ServiceSelectionPage().isServiceSelectionDisplayed(),
                "The service selection screen should be displayed after searching.");
    }

    @When("the user selects the service {string}")
    public void theUserSelectsTheService(String serviceName) {
        ReportManager.logInfo("Selecting service: " + serviceName);
        ServiceSelectionPage serviceSelectionPage = new ServiceSelectionPage();
        serviceSelectionPage.selectServiceByName(serviceName);
        Assertions.assertTrue(new ProfessionalSelectionPage().isProfessionalSelectionDisplayed(),
                "The professional selection screen should be displayed after selecting a service.");
    }

    @When("the user selects the professional {string}")
    public void theUserSelectsTheProfessional(String professionalName) {
        ReportManager.logInfo("Selecting professional: " + professionalName);
        ProfessionalSelectionPage professionalSelectionPage = new ProfessionalSelectionPage();
        professionalSelectionPage.selectProfessional(professionalName);
        Assertions.assertTrue(new BookingPage().isBookingScreenDisplayed(),
                "The booking screen should be displayed after selecting a professional.");
    }

    @When("the user schedules the appointment for date {string} and time {string}")
    public void theUserSchedulesTheAppointmentForDateAndTime(String date, String time) {
        ReportManager.logInfo("Scheduling appointment for date " + date + " and time " + time);
        new BookingPage().scheduleAppointment(date, time);
    }

    @When("the user confirms the booking")
    public void theUserConfirmsTheBooking() {
        ReportManager.logInfo("Confirming booking.");
        new BookingPage().confirmBooking();
    }

    @Then("the booking confirmation message {string} is displayed")
    public void theBookingConfirmationMessageIsDisplayed(String expectedMessage) {
        BookingPage bookingPage = new BookingPage();
        Assertions.assertTrue(bookingPage.isBookingConfirmationDisplayed(),
                "The booking confirmation message should be visible.");

        String actualMessage = bookingPage.getBookingConfirmationMessage();
        Assertions.assertTrue(actualMessage.contains(expectedMessage),
                "Expected confirmation message to contain: " + expectedMessage + " but was: " + actualMessage);
    }

    @Given("the user has an existing booking for service {string}")
    public void theUserHasAnExistingBookingForService(String serviceName) {
        ReportManager.logInfo("Preparing existing booking for service: " + serviceName);
        createBooking(serviceName, configReader.getString("defaultProfessional"),
                configReader.getString("defaultBookingDate"), configReader.getString("defaultBookingTime"));
    }

    @When("the user opens the booking history")
    public void theUserOpensTheBookingHistory() {
        ReportManager.logInfo("Opening booking history.");
        HomePage homePage = new HomePage();
        homePage.openBookingHistory();
        Assertions.assertTrue(new BookingHistoryPage().isBookingHistoryDisplayed(),
                "The booking history screen should be visible.");
    }

    @Then("the booking history shows the service {string}")
    public void theBookingHistoryShowsTheService(String serviceName) {
        Assertions.assertTrue(new BookingHistoryPage().hasBookingForService(serviceName),
                "The expected service should be present in booking history.");
    }

    @When("the user cancels the latest booking")
    public void theUserCancelsTheLatestBooking() {
        ReportManager.logInfo("Cancelling latest booking.");
        BookingHistoryPage bookingHistoryPage = new BookingHistoryPage();
        bookingHistoryPage.openLatestBooking();
        bookingHistoryPage.cancelLatestBooking();
    }

    @Then("the booking status is updated to {string}")
    public void theBookingStatusIsUpdatedTo(String expectedStatus) {
        String actualStatus = new BookingHistoryPage().getLatestBookingStatus();
        Assertions.assertTrue(actualStatus.contains(expectedStatus),
                "Expected booking status to contain: " + expectedStatus + " but was: " + actualStatus);
    }

    private void createBooking(String serviceName, String professionalName, String date, String time) {
        HomePage homePage = new HomePage();
        ServiceSelectionPage serviceSelectionPage = new ServiceSelectionPage();
        ProfessionalSelectionPage professionalSelectionPage = new ProfessionalSelectionPage();
        BookingPage bookingPage = new BookingPage();

        homePage.searchForService(serviceName);
        serviceSelectionPage.selectServiceByName(serviceName);
        professionalSelectionPage.selectProfessional(professionalName);
        bookingPage.scheduleAppointment(date, time);
        bookingPage.confirmBooking();

        Assertions.assertTrue(bookingPage.isBookingConfirmationDisplayed(),
                "The booking should be confirmed while preparing the test data.");
    }
}
