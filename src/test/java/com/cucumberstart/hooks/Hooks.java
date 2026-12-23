package com.cucumberstart.hooks;

import com.cucumberstart.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Hooks {
    private int stepNumber = 0;

    @Before
    public void setUp() {
        stepNumber = 0;
        DriverFactory.startBrowser();
    }

    // Capture and attach a screenshot after every Gherkin step by default.
    @AfterStep
    public void captureAfterStep(Scenario scenario) {
        if (Boolean.parseBoolean(System.getProperty("screenshotEachStep", "true"))) {
            stepNumber++;
            captureScreenshot(scenario, "After step " + stepNumber,
                scenarioFileName(scenario) + "-step-" + String.format("%03d", stepNumber) + ".png");
        }
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                captureScreenshot(scenario, "Final failure screenshot",
                    scenarioFileName(scenario) + "-failure.png");
            }
        } finally {
            DriverFactory.stopBrowser();
        }
    }

    private void captureScreenshot(Scenario scenario, String label, String fileName) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            if (driver instanceof TakesScreenshot) {
                byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(image, "image/png", label);
                Path folder = Path.of("output", "screenshots");
                Files.createDirectories(folder);
                Files.write(folder.resolve(fileName), image);
            }
        } catch (IllegalStateException ignored) {
            // Browser may not have started if setup failed.
        } catch (IOException e) {
            throw new RuntimeException("Could not save screenshot: " + fileName, e);
        }
    }

    private String scenarioFileName(Scenario scenario) {
        String safeName = scenario.getName().toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return safeName.isBlank() ? "scenario" : safeName;
    }
}
