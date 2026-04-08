@login @smoke
Feature: User authentication
  As a Bluma customer
  I want to authenticate in the mobile app
  So that I can book beauty professionals to provide services at home

  Background:
    Given the user is on the login screen

  Scenario: Successful login with valid credentials
    When the user logs in with email "qa.user@bluma.com" and password "Bluma@123"
    Then the home screen is displayed

  Scenario: Unsuccessful login with invalid password
    When the user logs in with email "qa.user@bluma.com" and password "WrongPassword!"
    Then an authentication error message "Invalid email or password" is displayed

  Scenario: Returning user lands on the home screen after login
    When the user logs in with email "qa.user@bluma.com" and password "Bluma@123"
    Then the welcome banner is visible on the home screen
