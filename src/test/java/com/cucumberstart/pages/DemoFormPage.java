package com.cucumberstart.pages;

import java.net.URL;
import java.time.Duration;
import java.util.Objects;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DemoFormPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By pageHeading = By.id("page-heading");
    private final By nameInput = By.id("name");
    private final By emailInput = By.id("email");
    private final By submitButton = By.id("submit-button");
    private final By successMessage = By.id("success-message");

    public DemoFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    private void pauseForVisibility(String action) {
        System.out.println("[BROWSER ACTION] " + action);
        long delay = Long.parseLong(System.getProperty("slowMo", "700"));
        if (delay > 0) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while slowing browser actions", e);
            }
        }
    }

    private WebElement highlight(By locator, String action) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});"
                + "arguments[0].style.outline='3px solid #ff9800';"
                + "arguments[0].style.outlineOffset='2px';", element);
        pauseForVisibility(action);
        return element;
    }

    public void openLocalDemo() {
        URL page = Objects.requireNonNull(
            getClass().getClassLoader().getResource("demo-form.html"),
            "demo-form.html was not found in src/test/resources"
        );
        System.out.println("[BROWSER ACTION] Navigate to local demo page: " + page);
        driver.get(page.toExternalForm());
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading));
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading)).getText();
    }

    public void enterName(String name) {
        WebElement element = highlight(nameInput, "Focus name field and type: " + name);
        element.clear();
        element.sendKeys(name);
        pauseForVisibility("Name entered");
    }

    public void enterEmail(String email) {
        WebElement element = highlight(emailInput, "Focus email field and type: " + email);
        element.clear();
        element.sendKeys(email);
        pauseForVisibility("Email entered");
    }

    public void submit() {
        WebElement button = highlight(submitButton, "Click Submit button");
        button.click();
        pauseForVisibility("Submit button clicked");
    }

    public String successMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMessage)).getText();
    }
}
