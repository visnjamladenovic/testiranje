package com.testiranje.debug;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

import java.util.List;

public class SiteDebugger {
    public static void main(String[] args) throws InterruptedException {
        WebDriver driver = new ChromeDriver();
        
        try {
            // Check registration page
            System.out.println("=" + "=".repeat(80));
            System.out.println("CHECKING REGISTRATION PAGE");
            System.out.println("=" + "=".repeat(80));
            
            driver.get("https://acoustic-union.com/en-ww/account/register");
            Thread.sleep(3000);
            
            System.out.println("\nCurrent URL: " + driver.getCurrentUrl());
            System.out.println("Page title: " + driver.getTitle());
            
            // Find all input fields
            List<WebElement> inputs = driver.findElements(By.tagName("input"));
            System.out.println("\n" + inputs.size() + " input fields found:");
            for (int i = 0; i < inputs.size(); i++) {
                WebElement inp = inputs.get(i);
                System.out.printf("%d. Type: %s, Name: %s, ID: %s, Placeholder: %s%n",
                    i + 1,
                    inp.getAttribute("type"),
                    inp.getAttribute("name"),
                    inp.getAttribute("id"),
                    inp.getAttribute("placeholder")
                );
            }
            
            // Find all buttons
            List<WebElement> buttons = driver.findElements(By.tagName("button"));
            System.out.println("\n" + buttons.size() + " buttons found:");
            for (int i = 0; i < buttons.size(); i++) {
                WebElement btn = buttons.get(i);
                System.out.printf("%d. Type: %s, Text: %s, Class: %s%n",
                    i + 1,
                    btn.getAttribute("type"),
                    btn.getText(),
                    btn.getAttribute("class")
                );
            }
            
            // Check login page
            System.out.println("\n" + "=".repeat(80));
            System.out.println("CHECKING LOGIN PAGE");
            System.out.println("=".repeat(80));
            
            driver.get("https://acoustic-union.com/en-ww/account/login");
            Thread.sleep(3000);
            
            System.out.println("\nCurrent URL: " + driver.getCurrentUrl());
            
            inputs = driver.findElements(By.tagName("input"));
            System.out.println("\n" + inputs.size() + " input fields found:");
            for (int i = 0; i < inputs.size(); i++) {
                WebElement inp = inputs.get(i);
                System.out.printf("%d. Type: %s, Name: %s, ID: %s, Placeholder: %s%n",
                    i + 1,
                    inp.getAttribute("type"),
                    inp.getAttribute("name"),
                    inp.getAttribute("id"),
                    inp.getAttribute("placeholder")
                );
            }
            
            // Check homepage navigation
            System.out.println("\n" + "=".repeat(80));
            System.out.println("CHECKING HOMEPAGE & NAVIGATION");
            System.out.println("=".repeat(80));
            
            driver.get("https://acoustic-union.com/en-ww");
            Thread.sleep(3000);
            
            // Find account/login links
            List<WebElement> links = driver.findElements(By.tagName("a"));
            System.out.println("\nAccount/Login related links:");
            for (WebElement link : links) {
                String href = link.getAttribute("href");
                String text = link.getText();
                if (href != null && (href.contains("account") || href.contains("login") || href.contains("register"))) {
                    System.out.printf("Link: %s -> %s%n", text, href);
                }
            }
            
            System.out.println("\n\nPress Ctrl+C to exit...");
            Thread.sleep(60000);
            
        } finally {
            driver.quit();
        }
    }
}
