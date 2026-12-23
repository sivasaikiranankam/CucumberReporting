package com.cucumberstart.steps;

import com.cucumberstart.driver.DriverFactory;
import com.cucumberstart.pages.DemoFormPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;

public class DemoFormSteps {
    private DemoFormPage demoFormPage() {
        return new DemoFormPage(DriverFactory.getDriver());
    }

    @Given("I open the local demo application")
    public void iOpenTheLocalDemoApplication() {
        demoFormPage().openLocalDemo();
    }

    @Then("I should see the heading {string}")
    public void iShouldSeeTheHeading(String expectedHeading) {
        Assert.assertEquals(expectedHeading, demoFormPage().heading());
    }

    @When("I enter name {string}")
    public void iEnterName(String name) {
        demoFormPage().enterName(name);
    }

    @When("I enter email {string}")
    public void iEnterEmail(String email) {
        demoFormPage().enterEmail(email);
    }

    @When("I submit the form")
    public void iSubmitTheForm() {
        demoFormPage().submit();
    }

    @Then("I should see the confirmation {string}")
    public void iShouldSeeTheConfirmation(String expectedMessage) {
        Assert.assertEquals(expectedMessage, demoFormPage().successMessage());
    }
}
