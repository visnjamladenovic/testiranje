# WebDriverWait Strategy - Best Practices Implemented

## Princip: 
- **WebDriverWait** = čekaj dok se nešto ne desi (page load, element visibility, URL change)
- **Thread.sleep** = simuliraj korisničku pauzu (typing, clicking, scrolling)

## Implementacija:

### ✅ WebDriverWait se koristi za:

1. **Čekanje na elemente PRE interakcije:**
   ```java
   WebElement emailField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
   emailField.sendKeys(email);
   ```

2. **Čekanje na clickable elemente:**
   ```java
   WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("...")));
   submitBtn.click();
   ```

3. **Čekanje na promenu URL-a nakon akcije:**
   ```java
   submitBtn.click();
   wait.until(ExpectedConditions.urlContains("moj-nalog"));
   ```

4. **Čekanje na page load:**
   ```java
   driver.get(url);
   wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
   ```

5. **Čekanje na višestruke uslove:**
   ```java
   wait.until(ExpectedConditions.or(
       ExpectedConditions.urlContains("search"),
       ExpectedConditions.urlContains("pretraga")
   ));
   ```

### ✅ Thread.sleep se koristi SAMO za:

1. **Simulacija kucanja (100ms):**
   ```java
   emailField.sendKeys(email);
   Thread.sleep(100); // User typing pause
   ```

2. **Simulacija scroll pauzе (200ms):**
   ```java
   js.executeScript("arguments[0].scrollIntoView();", element);
   Thread.sleep(200); // Smooth scroll pause
   ```

3. **Čekanje na animacije (500ms):**
   ```java
   addToCartBtn.click();
   Thread.sleep(500); // Cart update animation
   ```

4. **Cookie acceptance (200ms):**
   ```java
   cookieBtn.click();
   Thread.sleep(200); // Cookie banner close animation
   ```

## Rezultat:
- ⚡ **Brži testovi** - ne čeka više nego što treba
- 🎯 **Stabilniji testovi** - explicit wait na elemente
- 🤖 **Realističniji testovi** - simulacija korisničkog ponašanja
- 📝 **Čitljiviji kod** - jasno zašto se čeka

