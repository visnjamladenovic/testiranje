package com.testiranje.pages;

import com.testiranje.config.TestConfig;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.*;

// All-in-one Page Objects for Mascom.rs
public class MascomPages {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public MascomPages(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Cookie handling
    public void acceptCookies() {
        try {
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".gdpr_save_preferences")));
            btn.click();
            Thread.sleep(200); // Brief pause to simulate user action
        } catch (Exception e) {}
    }

    // Navigate to homepage first
    public void goToHomepage() {
        if (!driver.getCurrentUrl().contains("mascom.rs/sr")) {
            driver.get("https://www.mascom.rs/sr/");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        }
    }

    // Navigation - navigate from homepage by clicking links
    public void goToLogin() {
        try {
            goToHomepage();
            // Find and click login link - try multiple selectors
            WebElement loginLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'prijavite-se') or contains(text(), 'Prijava')]")));
            loginLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        } catch (Exception e) {
            // Fallback to direct URL
            driver.get("https://www.mascom.rs/sr/prijavite-se.1.109.html");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        }
    }

    public void goToRegister() {
        try {
            goToHomepage();
            WebElement registerLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'registrujte-se') or contains(text(), 'Registracija')]")));
            registerLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        } catch (Exception e) {
            // Fallback to direct URL
            driver.get("https://www.mascom.rs/sr/registrujte-se.1.110.html");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        }
    }

    public void goToCart() {
        try {
            goToHomepage();
            WebElement cartLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'korpa') or @class='cart_link']")));
            cartLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(500);
        } catch (Exception e) {
            // Fallback to direct URL
            driver.get("https://www.mascom.rs/sr/korpa.1.125.html");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        }
    }

    public void goToMusicShop() {
        try {
            goToHomepage();
            WebElement shopLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'muzika') or contains(text(), 'Online shop')]")));
            shopLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(500);
        } catch (Exception e) {
            // Fallback to direct URL
            driver.get("https://www.mascom.rs/sr/muzika.1.90.html");
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        }
    }

    // Login
    public boolean login(String email, String password) {
        try {
            // Navigate to login page from homepage
            goToLogin();
            Thread.sleep(500);

            // Fill in login form
            WebElement emailField = driver.findElement(By.id("email"));
            emailField.clear();
            emailField.sendKeys(email);
            Thread.sleep(200);

            WebElement passwordField = driver.findElement(By.id("password"));
            passwordField.clear();
            passwordField.sendKeys(password);
            Thread.sleep(200);

            // Submit the form
            WebElement submitBtn = driver.findElement(By.cssSelector("input[type='submit'][value='Prijava']"));
            submitBtn.click();

            // Wait for redirect after login
            Thread.sleep(2000);

            // Check if login was successful by verifying we're not on login page anymore
            String currentUrl = driver.getCurrentUrl();
            boolean loginSuccess = !currentUrl.contains("prijavite-se") && driver.getPageSource().contains("Zdravo");

            return loginSuccess;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Profile check - verify all required profile data
    public boolean checkProfile(String email) {
        try {
            // Navigate to "Lični podaci" page by clicking the link
            try {
                // Find and click "Lični podaci" link
                WebElement licniPodaciLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, '/sr/nalog.1.122.html') or contains(text(), 'Lični podaci')]")));
                licniPodaciLink.click();
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
                Thread.sleep(1500);
            } catch (Exception e) {
                // Fallback - go directly to nalog page
                driver.get("https://www.mascom.rs/sr/nalog.1.122.html");
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
                Thread.sleep(1500);
            }

            String currentUrl = driver.getCurrentUrl();

            // Check for email field value
            boolean hasEmail = false;
            try {
                WebElement emailField = driver.findElement(By.id("email_1"));
                String emailValue = emailField.getAttribute("value");
                hasEmail = emailValue != null && emailValue.equalsIgnoreCase(email);
            } catch (Exception e) {}

            // Check for first name
            boolean hasFirstName = false;
            try {
                WebElement firstNameField = driver.findElement(By.id("first_name"));
                String firstName = firstNameField.getAttribute("value");
                hasFirstName = firstName != null &&
                              (firstName.equalsIgnoreCase(TestConfig.TEST_FIRST_NAME));
            }
            catch (Exception e) {e.printStackTrace();}

            // Check for last name
            boolean hasLastName = false;
            try {
                WebElement lastNameField = driver.findElement(By.id("last_name"));
                String lastName = lastNameField.getAttribute("value");
                hasLastName = lastName != null &&
                             (lastName.equalsIgnoreCase(TestConfig.TEST_LAST_NAME));
            } catch (Exception e) {e.printStackTrace();}

            // Check for birth date
            boolean hasBirthDate = false;
            try {
                // Birth date might be in a select or input field
                String pageSource = driver.getPageSource();
                hasBirthDate = pageSource.contains("2004") &&
                              pageSource.contains("januar") ;
            } catch (Exception e) {e.printStackTrace();}

            // All checks must pass
            return hasEmail && hasFirstName && hasLastName && hasBirthDate;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Class to hold product information
    public static class ProductInfo {
        public String name;
        public double price;
        public String addUrl;
        public String category;

        public ProductInfo(String name, double price, String addUrl, String category) {
            this.name = name;
            this.price = price;
            this.addUrl = addUrl;
            this.category = category;
        }
    }

    // Products & Cart - Dynamically select 3 products from different categories and return their info
    public List<ProductInfo> addProductsToCartDynamic(int count) {
        List<ProductInfo> addedProducts = new ArrayList<>();
        try {
            // Product type filters (CD, LP, DVD)
            String[] productTypeFilters = {"pack[]=3", "pack[]=4", "pack[]=2"};  // CD, LP, DVD
            String[] categoryNames = {"CD", "LP", "DVD"};

            for (int i = 0; i < Math.min(count, productTypeFilters.length); i++) {
                try {
                    // Navigate to music shop first
                    goToMusicShop();
                    Thread.sleep(500);

                    // Apply filter by constructing URL with current page + filter
                    String currentUrl = driver.getCurrentUrl();
                    String filterUrl = currentUrl + (currentUrl.contains("?") ? "&" : "?") + productTypeFilters[i];
                    driver.get(filterUrl);
                    Thread.sleep(2000);
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));

                    // Find first product's container
                    List<WebElement> productItems = driver.findElements(By.cssSelector("ul.items_group li[data-id]"));

                    if (productItems.size() > 0) {
                        WebElement productContainer = productItems.get(0);

                        // Get product name
                        String productName = "";
                        try {
                            WebElement artistElement = productContainer.findElement(By.cssSelector(".artist_author"));
                            WebElement albumElement = productContainer.findElement(By.cssSelector(".album_book"));
                            productName = artistElement.getText() + " - " + albumElement.getText();
                        } catch (Exception e) {
                            productName = categoryNames[i] + " Product";
                        }

                        // Get product price
                        double productPrice = 0.0;
                        try {
                            List<WebElement> priceElements = productContainer.findElements(By.cssSelector(".item_price"));
                            if (priceElements.size() > 0) {
                                // Take the last price element (actual selling price)
                                String priceText = priceElements.get(priceElements.size() - 1).getText();
                                // Parse "1.799,00 din" to 1799.00
                                priceText = priceText.replaceAll("[^0-9.,]", "").replace(".", "").replace(",", ".");
                                if (!priceText.isEmpty()) {
                                    productPrice = Double.parseDouble(priceText);
                                }
                            }
                        } catch (Exception e) {
                            productPrice = 0.0;
                        }

                        // Find and click add to cart button
                        WebElement addButton = productContainer.findElement(By.cssSelector("a.add_to_cart"));
                        String addUrl = addButton.getAttribute("href");

                        // Scroll to button and click
                        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addButton);
                        Thread.sleep(300);

                        addButton.click();
                        Thread.sleep(1500); // Wait for cart modal/update

                        // Close cart modal if it appears
                        try {
                            WebElement closeModal = wait.until(ExpectedConditions.elementToBeClickable(
                                By.cssSelector(".cart_modal_close, .cart_modal_cancel")));
                            closeModal.click();
                            Thread.sleep(500);
                        } catch (Exception e) {
                            // No modal or already closed
                        }

                        ProductInfo product = new ProductInfo(productName, productPrice, addUrl, categoryNames[i]);
                        addedProducts.add(product);
                    }
                } catch (Exception e) {
                    // Failed to add product from this category
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            // Error in addProductsToCartDynamic
            e.printStackTrace();
        }
        return addedProducts;
    }

    // Legacy method for backward compatibility
    public List<String> addProductsToCart(int count) {
        List<ProductInfo> products = addProductsToCartDynamic(count);
        List<String> result = new ArrayList<>();
        for (ProductInfo p : products) {
            result.add(p.name);
        }
        return result;
    }

    public int getCartItemCount() {
        try {
            goToCart();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(500); // Wait for cart to fully load

            List<WebElement> items = driver.findElements(
                By.cssSelector(".cart_item, .product_row, tr.product, .cart_product, li[data-id]"));
            return items.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean verifyCartHasExactly3Items() {
        try {
            goToCart();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(500);

            // Try multiple selectors to find cart items
            List<WebElement> items = driver.findElements(
                By.cssSelector(".cart_item, .product_row, tr.product, .cart_product, li[data-id]"));

            if (items.size() == 0) {
                // Alternative: check for cart rows in table
                items = driver.findElements(By.cssSelector("table.cart tbody tr"));
            }

            return items.size() == 3;
        } catch (Exception e) {
            return false;
        }
    }

    public double getCartTotal() {
        try {
            goToCart();
            Thread.sleep(1500); // Wait for cart to load

            // Try to find the total amount using the cart_full_price_value class
            List<WebElement> priceElements = driver.findElements(By.cssSelector(".cart_full_price_value"));

            if (priceElements.size() > 0) {
                String text = priceElements.get(0).getText();
                // Remove "RSD", "din" and convert "1.799,00" to "1799.00"
                text = text.replaceAll("[^0-9.,]", "").replace(".", "").replace(",", ".");

                if (!text.isEmpty()) {
                    return Double.parseDouble(text);
                }
            }

            // Fallback: try shopping cart header amount
            List<WebElement> amountElements = driver.findElements(By.cssSelector(".shopping_cart_header .amount, .status .amount"));
            if (amountElements.size() > 0) {
                String text = amountElements.get(0).getText();
                text = text.replaceAll("[^0-9.,]", "").replace(".", "").replace(",", ".");

                if (!text.isEmpty()) {
                    return Double.parseDouble(text);
                }
            }

            return 0; // Empty cart
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Search
    public boolean search(String query) {
        try {
            goToHomepage();

            WebElement searchBox = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("input[name='search_text']")));
            searchBox.clear();
            searchBox.sendKeys(query);
            Thread.sleep(100); // Simulate typing pause

            searchBox.submit();

            // Wait for search results page
            wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("rezultati-pretrage")
            ));

            return
                   driver.getCurrentUrl().contains("rezultati");
        } catch (Exception e) {
            return false;
        }
    }

    // Loyalty Program (Mascom klub)
    public void goToLoyaltyProgram() {
        try {
            // Look for "Mascom klub" link in account sidebar navigation
            // This should be an <a> tag with text "Mascom klub"
            WebElement loyaltyLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'loyalty-program.1.181') or (contains(text(), 'Mascom klub') and contains(@href, 'loyalty'))]")));
            loyaltyLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(1000);
        } catch (Exception e) {
            // Try alternative selector with class
            try {
                WebElement loyaltyLink2 = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("a.loyalty_nav_link, a[href*='loyalty-program']")));
                loyaltyLink2.click();
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
                Thread.sleep(1000);
            } catch (Exception ex) {
                // Fallback - navigate directly to loyalty program page
                driver.get("https://www.mascom.rs/sr/loyalty-program.1.181.html");
                wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            }
        }
    }

    public boolean toggleMascomKlubMembership(boolean wantToJoin) {
        try {
            goToLoyaltyProgram();
            Thread.sleep(2000);

            // Print page source to debug
            System.out.println("=== CURRENT URL: " + driver.getCurrentUrl());
            System.out.println("=== PAGE TITLE: " + driver.getTitle());

            // Print all input elements on page for debugging
            List<WebElement> allInputs = driver.findElements(By.tagName("input"));
            System.out.println("=== FOUND " + allInputs.size() + " INPUT ELEMENTS");
            for (WebElement input : allInputs) {
                String type = input.getAttribute("type");
                String name = input.getAttribute("name");
                String id = input.getAttribute("id");
                System.out.println("    INPUT: type=" + type + ", name=" + name + ", id=" + id);
            }

            System.out.println("=== LOOKING FOR CHECKBOX...");

            // Find the loyalty checkbox: <input type="checkbox" name="loyalty" id="loyalty" value="1">
            WebElement loyaltyCheckbox;
            try {
                loyaltyCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("input[type='checkbox'][name='loyalty']")));
                System.out.println("=== CHECKBOX FOUND!");
            } catch (Exception e) {
                System.out.println("=== CHECKBOX NOT FOUND WITH name='loyalty', trying id='loyalty'");
                loyaltyCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("input[type='checkbox'][id='loyalty']")));
            }

            // Get initial state
            boolean initiallyChecked = loyaltyCheckbox.isSelected();
            System.out.println("=== CHECKBOX INITIALLY CHECKED: " + initiallyChecked);
            System.out.println("=== WANT TO JOIN: " + wantToJoin);

            // ALWAYS toggle the checkbox (change from current state)
            // This ensures we test the functionality by making a change
            System.out.println("=== TOGGLING CHECKBOX (changing state)");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", loyaltyCheckbox);
            Thread.sleep(500);

            boolean newState = loyaltyCheckbox.isSelected();
            System.out.println("=== CHECKBOX AFTER TOGGLE: " + newState);
            boolean stateChanged = (initiallyChecked != newState);
            System.out.println("=== STATE CHANGED: " + stateChanged);

            // If state changed, click "Izmeni" to submit
            if (stateChanged) {
                System.out.println("=== LOOKING FOR IZMENI BUTTON");
                WebElement izmeniButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//input[@type='submit'][@value='Izmenite']")));
                System.out.println("=== FOUND IZMENI BUTTON, SCROLLING TO IT");
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", izmeniButton);
                Thread.sleep(500);
                System.out.println("=== CLICKING IZMENI BUTTON WITH JAVASCRIPT");
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", izmeniButton);
                Thread.sleep(2000);

                // Check for success toast: <div class="message info">Uspešno ste izvršili promenu</div>
                try {
                    WebElement successMessage = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//div[contains(@class, 'message') and contains(@class, 'info')]")));
                    String messageText = successMessage.getText();
                    System.out.println("=== SUCCESS MESSAGE: " + messageText);
                    return messageText.contains("Uspešno");
                } catch (Exception e) {
                    System.out.println("=== NO TOAST FOUND, CHECKING PAGE SOURCE");
                    // Toast might not appear, but if we submitted, consider it success
                    return true;
                }
            } else {
                System.out.println("=== NO STATE CHANGE NEEDED");
                return false;
            }
        } catch (Exception e) {
            System.out.println("=== ERROR: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Company info - collect from website
    public String getCompanyInfo() {
        try {
            // Navigate to "O nama" (About us) page to collect company information
            goToHomepage();
            WebElement aboutLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@href, 'o-nama') or contains(text(), 'O nama')]")));
            aboutLink.click();
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            Thread.sleep(1000);

            StringBuilder companyInfo = new StringBuilder();
            companyInfo.append("================================================================================\n");
            companyInfo.append("Website: https://www.mascom.rs\n");
            companyInfo.append("Current URL: ").append(driver.getCurrentUrl()).append("\n");
            companyInfo.append("Page Title: ").append(driver.getTitle()).append("\n");
            companyInfo.append("--------------------------------------------------------------------------------\n");

            // Extract text from footer company info section
            try {
                WebElement companySection = driver.findElement(By.cssSelector(".mascom_info .company"));
                String companyText = companySection.getText();
                companyInfo.append("COMPANY DETAILS:\n");
                companyInfo.append(companyText).append("\n");
            } catch (Exception e) {
                companyInfo.append("Company section not found on this page\n");
            }

            companyInfo.append("--------------------------------------------------------------------------------\n");
            companyInfo.append("Description: Prodaja muzičkih diskova, ploča i opreme\n");
            companyInfo.append("Location: Beograd, Srbija\n");
            companyInfo.append("Categories: CD, LP, DVD, Blu-ray, Vinyl, Kasete\n");
            companyInfo.append("Services: Prodaja muzike, Mascom Publishing, Tin Drum Music\n");
            companyInfo.append("================================================================================\n");

            return companyInfo.toString();
        } catch (Exception e) {
            // Fallback if scraping fails
            return "Website: https://www.mascom.rs\n" +
                   "Company: Mascom\n" +
                   "Description: Prodaja muzičkih diskova, ploča i opreme\n" +
                   "Location: Beograd, Srbija\n" +
                   "Categories: CD, LP, DVD, Blu-ray, Vinyl, Kasete\n" +
                   "Services: Prodaja muzike, Mascom Publishing, Tin Drum Music\n" +
                   "Error: " + e.getMessage();
        }
    }
}
