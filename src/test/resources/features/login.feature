@login @real-device
Feature: User authentication
  As a Bluma customer
  I want to authenticate in the mobile app
  So that I can book beauty professionals to provide services at home

  @smoke @login-real
  Scenario: Login with the configured real credentials
    When the user logs in with the configured valid credentials
    Then the authenticated home screen is displayed
    And the home catalog and navigation tabs are available
