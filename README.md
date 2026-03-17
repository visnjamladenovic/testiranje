# Mascom.rs - Selenium Test Automation Project

**Student:** Visnja Mladenovic  
**Subject:** Testiranje Softvera  
**Web Application:** https://www.mascom.rs/sr/

## Opis Projekta

Ovaj projekat predstavlja kompletnu automatizaciju testiranja web aplikacije **Mascom.rs** korišćenjem Selenium WebDriver-a i JUnit 5.

## Tehnologije

- Java 21
- Selenium WebDriver 4.25.0
- JUnit 5.11.3
- Maven

## Testovi (10 ukupno)

### Obavezni (7):
1. User Registration (preskočeno - koristi se postojeći nalog)
2. User Login
3. Profile Data Verification
4. Add 3 Products from Different Categories
5. Cart Total Price Verification
6. Performance Testing (6 pages + average)
7. Company Information Collection

### Bonus (3):
8. Search Functionality
9. Category Navigation
10. Cart Item Count

## VAŽNO - Pre pokretanja:

1. Kreiraj nalog na https://www.mascom.rs/sr/registrujte-se.1.110.html
2. Ažuriraj `src/test/java/com/testiranje/config/TestConfig.java`:
   ```java
   public static final String TEST_EMAIL = "tvoj.email@example.com";
   public static final String TEST_PASSWORD = "tvojPassword";
   ```

## Pokretanje

```bash
./mvnw clean test
```

Ili u IntelliJ IDEA: Desni klik na `MascomTestSuite.java` → Run

## Izveštaj

Nakon testiranja generiše se `test-report.txt` sa detaljnim rezultatima.

**Autor:** Visnja Mladenovic
