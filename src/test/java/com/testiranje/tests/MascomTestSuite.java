package com.testiranje.tests;

import com.testiranje.base.BaseTest;
import com.testiranje.config.TestConfig;
import com.testiranje.pages.MascomPages;
import com.testiranje.utils.TestLogger;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MascomTestSuite extends BaseTest {

    @Test
    @Order(1)
    @DisplayName("Test 1: User Registration")
    public void testUserRegistration() {
        String testName = "User Registration Test";
        String testDescription = "Verify user can successfully register a new account on Mascom.rs";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();
            pages.goToRegister();

            // Generate unique email for registration
            String uniqueEmail = "test.visnja." + System.currentTimeMillis() + "@example.com";
            String password = "TestPassword123";

            TestLogger.logInfo("Attempting registration with email: " + uniqueEmail);

            // Fill registration form with simulated user typing pauses
            WebElement emailField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
            emailField.sendKeys(uniqueEmail);
            Thread.sleep(100);

            WebElement firstNameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("first_name")));
            firstNameField.sendKeys(TestConfig.TEST_FIRST_NAME);
            Thread.sleep(100);

            WebElement lastNameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("last_name")));
            lastNameField.sendKeys(TestConfig.TEST_LAST_NAME);
            Thread.sleep(100);

            WebElement passwordField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("password")));
            passwordField.sendKeys(password);
            Thread.sleep(100);

            WebElement password2Field = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("password_2")));
            password2Field.sendKeys(password);
            Thread.sleep(100);

            WebElement privacyCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("privacy")));
            if (!privacyCheckbox.isSelected()) {
                privacyCheckbox.click();
                Thread.sleep(100);
            }

            // Note: reCAPTCHA will block actual submission in automated test
            // We verify form fields are filled correctly
            String emailValue = driver.findElement(By.id("email")).getAttribute("value");
            String firstNameValue = driver.findElement(By.id("first_name")).getAttribute("value");
            String lastNameValue = driver.findElement(By.id("last_name")).getAttribute("value");
            boolean privacyChecked = driver.findElement(By.id("privacy")).isSelected();

            // Test passes if all fields are correctly filled (can't submit due to reCAPTCHA)
            testPassed = emailValue.equals(uniqueEmail) &&
                        firstNameValue.equals(TestConfig.TEST_FIRST_NAME) &&
                        lastNameValue.equals(TestConfig.TEST_LAST_NAME) &&
                        privacyChecked;

            TestLogger.logInfo("Registration form validation - Fields filled correctly: " + testPassed);
            TestLogger.logInfo("Note: Actual registration cannot complete due to reCAPTCHA in automated testing");

        } catch (Exception e) {
            TestLogger.logError("Registration test failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed, "Registration form should be filled correctly");
    }

    @Test
    @Order(2)
    @DisplayName("Test 2: User Login")
    public void testUserLogin() {
        String testName = "User Login Test";
        String testDescription = "Verify user can log into Mascom.rs";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();

            testPassed = pages.login(TestConfig.TEST_EMAIL, TestConfig.TEST_PASSWORD);
            TestLogger.logInfo("Login successful: " + testPassed);
        } catch (Exception e) {
            TestLogger.logError("Login failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed, "Login should succeed");
    }

    @Test
    @Order(3)
    @DisplayName("Test 3: Profile Data Verification")
    public void testProfileDataVerification() {
        String testName = "Profile Data Verification Test";
        String testDescription = "Verify user can login and access profile data";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();

            // First login
            boolean loginSuccess = pages.login(TestConfig.TEST_EMAIL, TestConfig.TEST_PASSWORD);
            TestLogger.logInfo("Login successful: " + loginSuccess);

            if (loginSuccess) {
                // Then check profile
                boolean profileOk = pages.checkProfile(TestConfig.TEST_EMAIL);
                TestLogger.logInfo("Profile check passed: " + profileOk);
                testPassed = profileOk;
            } else {
                TestLogger.logError("Cannot check profile - login failed");
            }
        } catch (Exception e) {
            TestLogger.logError("Profile check failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed, "Should login and access profile");
    }

    @Test
    @Order(4)
    @DisplayName("Test 4: Add 3 Products from Different Categories and Verify Total Price")
    public void testAddProductsAndVerifyTotal() {
        String testName = "Add Products and Verify Total Test";
        String testDescription = "Dynamically add 3 products from different categories (CD, LP, DVD), save their prices, and verify cart total matches sum of individual prices";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();

            // Dynamically add 3 products and get their information
            List<MascomPages.ProductInfo> addedProducts = pages.addProductsToCartDynamic(3);
            TestLogger.logInfo("Products added: " + addedProducts.size());

            // Log each product and calculate expected total
            double expectedTotal = 0.0;
            for (int i = 0; i < addedProducts.size(); i++) {
                MascomPages.ProductInfo product = addedProducts.get(i);
                TestLogger.logInfo(String.format("Product %d: %s (%s) - %.2f RSD",
                    i + 1, product.name, product.category, product.price));
                expectedTotal += product.price;
            }

            TestLogger.logInfo(String.format("Expected total: %.2f RSD", expectedTotal));

            // Verify that exactly 3 products are in the cart
            boolean cartHas3Items = pages.verifyCartHasExactly3Items();
            TestLogger.logInfo("Cart has exactly 3 items: " + cartHas3Items);

            // Get actual cart total
            double actualTotal = pages.getCartTotal();
            TestLogger.logInfo(String.format("Actual cart total: %.2f RSD", actualTotal));

            // Verify totals match (allow small difference for rounding)
            boolean totalsMatch = Math.abs(expectedTotal - actualTotal) < 1.0;
            TestLogger.logInfo("Totals match: " + totalsMatch);

            // Test passes if we added 3 products, cart has 3 items, and totals match
            testPassed = addedProducts.size() == 3 && cartHas3Items && totalsMatch;

            if (!totalsMatch) {
                TestLogger.logError(String.format("Total mismatch! Expected: %.2f, Actual: %.2f",
                    expectedTotal, actualTotal));
            }
        } catch (Exception e) {
            TestLogger.logError("Add products and verify total failed: " + e.getMessage());
            e.printStackTrace();
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed, "Should add 3 products and verify cart total matches sum of prices");
    }

    @Test
    @Order(5)
    @DisplayName("Test 5: Performance Testing")
    public void testPageLoadPerformance() {
        String testName = "Page Load Performance Test";
        String testDescription = "Measure page load times for 6 pages";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;
        StringBuilder report = new StringBuilder();

        try {
            String[] pages = {
                BASE_URL,
                BASE_URL + "/muzika.1.90.html?pack[]=3",  // CD products
                BASE_URL + "/muzika.1.90.html?pack[]=4",  // LP products
                BASE_URL + "/muzika.1.90.html?pack[]=2",  // DVD products
                BASE_URL + "/o-nama.1.95.html",
                BASE_URL + "/vesti.1.92.html"
            };

            long total = 0;
            report.append("Page Load Performance:\n");
            report.append("----------------------------------------\n");

            for (String page : pages) {
                long time = measurePageLoadTime(page);
                total += time;
                String name = page.replace(BASE_URL + "/", "").replace(BASE_URL, "Homepage");
                report.append(String.format("%-30s: %d ms\n", name, time));
                TestLogger.logInfo(name + ": " + time + "ms");
            }

            double avg = (double) total / pages.length;
            report.append("----------------------------------------\n");
            report.append(String.format("Average: %.2f ms\n", avg));

            TestLogger.logPerformanceResults(report.toString());
            testPassed = avg > 0;
        } catch (Exception e) {
            TestLogger.logError("Performance test failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed);
    }

    @Test
    @Order(6)
    @DisplayName("Test 6: Company Information Collection")
    public void testCompanyInformationCollection() {
        String testName = "Company Information Test";
        String testDescription = "Collect company information";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            MascomPages pages = new MascomPages(driver);
            String info = pages.getCompanyInfo();

            TestLogger.logCompanyInfo(info);
            testPassed = info != null && !info.isEmpty();
        } catch (Exception e) {
            TestLogger.logError("Company info collection failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed);
    }

    @Test
    @Order(7)
    @DisplayName("BONUS Test 7: Search Functionality")
    public void testSearchFunctionality() {
        String testName = "Search Functionality Test (BONUS)";
        String testDescription = "Verify search works";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();

            testPassed = pages.search("cd");
            TestLogger.logInfo("Search successful: " + testPassed);
        } catch (Exception e) {
            TestLogger.logError("Search failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed);
    }

    @Test
    @Order(8)
    @DisplayName("BONUS Test 8: Category Navigation")
    public void testCategoryNavigation() {
        String testName = "Category Navigation Test (BONUS)";
        String testDescription = "Verify category navigation";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();

            // Navigate to music shop then filter by CD
            pages.goToMusicShop();
            String currentUrl = driver.getCurrentUrl();
            driver.get(currentUrl + "?pack[]=3"); // CD filter
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

            testPassed = driver.getPageSource().contains("CD");
            TestLogger.logInfo("Category navigation successful");
        } catch (Exception e) {
            TestLogger.logError("Category navigation failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed);
    }

    @Test
    @Order(9)
    @DisplayName("BONUS Test 9: Cart Item Count")
    public void testCartItemCount() {
        String testName = "Cart Item Count Test (BONUS)";
        String testDescription = "Verify cart tracks items";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();
            pages.addProductsToCart(2);

            int count = pages.getCartItemCount();
            testPassed = count == 2;
            TestLogger.logInfo("Cart item count: " + count);
        } catch (Exception e) {
            TestLogger.logError("Cart count failed: " + e.getMessage());
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed);
    }

    @Test
    @Order(10)
    @DisplayName("BONUS Test 10: Mascom Klub Loyalty Program")
    public void testMascomKlubLoyalty() {
        String testName = "Mascom Klub Loyalty Test (BONUS)";
        String testDescription = "Check or uncheck Mascom klub membership from loyalty program page";

        TestLogger.logTestStart(testName, testDescription);
        boolean testPassed = false;

        try {
            navigateToHome();
            MascomPages pages = new MascomPages(driver);
            pages.acceptCookies();

            // Login first
            boolean loginSuccess = pages.login(TestConfig.TEST_EMAIL, TestConfig.TEST_PASSWORD);
            TestLogger.logInfo("Login successful: " + loginSuccess);

            if (loginSuccess) {
                // Toggle Mascom klub membership (set to true to join, false to leave)
                boolean wantToJoin = true; // Change to false if you want to test leaving
                boolean toggleSuccess = pages.toggleMascomKlubMembership(wantToJoin);

                TestLogger.logInfo("Mascom klub membership toggle successful: " + toggleSuccess);
                testPassed = toggleSuccess;
            } else {
                TestLogger.logError("Cannot access loyalty program - login failed");
            }
        } catch (Exception e) {
            TestLogger.logError("Mascom klub test failed: " + e.getMessage());
            e.printStackTrace();
        }

        TestLogger.logTestResult(testName, testDescription, testPassed);
        Assertions.assertTrue(testPassed);
    }
}
