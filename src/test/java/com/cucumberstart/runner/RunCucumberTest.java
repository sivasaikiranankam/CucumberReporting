package com.cucumberstart.runner;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "com.cucumberstart",
    plugin = {
        "pretty",
        "html:output/cucumber-reports/cucumber.html",
        "json:output/cucumber-reports/cucumber.json"
    },
    monochrome = true
)
public class RunCucumberTest {
}
