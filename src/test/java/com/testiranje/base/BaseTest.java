package com.testiranje.base;

import com.testiranje.utils.TestLogger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BaseTest {
    protected static WebDriver driver;
    protected static WebDriverWait wait;
    protected static final String BASE_URL = "https://www.mascom.rs/sr";
    protected static final int TIMEOUT = 10;

    @BeforeAll
    public static void setUpAll() {
        TestLogger.initialize();
        TestLogger.logInfo("Test suite initialization started");
    }

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.setPageLoadStrategy(org.openqa.selenium.PageLoadStrategy.EAGER);

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));

        TestLogger.logInfo("WebDriver initialized successfully");
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            TestLogger.logInfo("WebDriver closed");
        }
    }

    @AfterAll
    public static void tearDownAll() {
        TestLogger.closeReport();
        TestLogger.logInfo("Test suite execution completed");
    }

    protected void navigateToHome() {
        driver.get(BASE_URL);
        TestLogger.logInfo("Navigated to homepage: " + BASE_URL);
    }

    protected long measurePageLoadTime(String url) {
        long startTime = System.currentTimeMillis();
        driver.get(url);
        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }
}
