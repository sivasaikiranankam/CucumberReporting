Feature: Local demo form

  Scenario: Verify the demo application opens
    Given I open the local demo application
    Then I should see the heading "Cucumber Start Demo"

  Scenario: Submit the demo form successfully
    Given I open the local demo application
    When I enter name "Siva"
    And I enter email "siva@example.com"
    And I submit the form
    Then I should see the confirmation "Thank you, Siva! Your form was submitted."
