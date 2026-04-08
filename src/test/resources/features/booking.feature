@booking @regression
Feature: Home beauty service booking
  As a Bluma customer
  I want to search for services, book professionals, and manage my appointments
  So that I can schedule beauty services at home with confidence

  Background:
    Given the user is logged in with valid credentials

  @e2e
  Scenario: Search for a beauty service and confirm a booking
    When the user searches for the service "Massage"
    And the user selects the service "Massage"
    And the user selects the professional "Ana Souza"
    And the user schedules the appointment for date "2026-04-15" and time "10:00 AM"
    And the user confirms the booking
    Then the booking confirmation message "Booking confirmed" is displayed

  @history
  Scenario: View booking history after confirming a booking
    Given the user has an existing booking for service "Manicure"
    When the user opens the booking history
    Then the booking history shows the service "Manicure"

  @cancel
  Scenario: Cancel an existing booking
    Given the user has an existing booking for service "Haircut"
    When the user opens the booking history
    And the user cancels the latest booking
    Then the booking status is updated to "Cancelled"
