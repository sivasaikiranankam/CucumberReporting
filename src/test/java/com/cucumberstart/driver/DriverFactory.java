package com.cucumberstart.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

public final class DriverFactory {
    private static WebDriver driver;

    private DriverFactory() {
    }

    public static WebDriver startBrowser() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        if ("edge".equals(browser)) {
            EdgeOptions options = new EdgeOptions();
            if (headless) options.addArguments("--headless=new");
            options.addArguments("--disable-notifications");
            driver = new EdgeDriver(options);
        } else if ("chrome".equals(browser)) {
            ChromeOptions options = new ChromeOptions();
            if (headless) options.addArguments("--headless=new");
            options.addArguments("--disable-notifications");
            driver = new ChromeDriver(options);
        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser + ". Use chrome or edge.");
        }

        driver.manage().window().maximize();
        return driver;
    }

    public static WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("Browser has not been started. Check the Cucumber hooks.");
        }
        return driver;
    }

    public static void stopBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
