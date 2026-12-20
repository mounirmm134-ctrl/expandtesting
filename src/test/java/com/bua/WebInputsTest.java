package com.bua;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WebInputsTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("https://practice.expandtesting.com/inputs");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("input-number")));
    }

    @Test
    public void displayValidInputsInAllFields() {
        driver.findElement(By.id("input-number")).sendKeys("123");
        driver.findElement(By.id("input-text")).sendKeys("Hello");
        driver.findElement(By.id("input-password")).sendKeys("Pass123");
        driver.findElement(By.id("input-date")).sendKeys("12202026");   // mm/dd/yyyy - 12/20/2026

        driver.findElement(By.id("btn-display-inputs")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("output-number")));

        assertTrue(driver.findElement(By.id("output-number")).getText().contains("123"));
        assertTrue(driver.findElement(By.id("output-text")).getText().contains("Hello"));
        assertTrue(driver.findElement(By.id("output-password")).getText().contains("Pass123"));
        assertTrue(driver.findElement(By.id("output-date")).getText().contains("2026"));
    }

    
    @Test
    public void clearInputsEmptiesAllFields() {
        driver.findElement(By.id("input-number")).sendKeys("55");
        driver.findElement(By.id("input-text")).sendKeys("abc");
        driver.findElement(By.id("input-password")).sendKeys("secret");
        driver.findElement(By.id("input-date")).sendKeys("01152026");   // 01/15/2026

        driver.findElement(By.id("btn-clear-inputs")).click();

        assertEquals("", driver.findElement(By.id("input-number")).getAttribute("value"));
        assertEquals("", driver.findElement(By.id("input-text")).getAttribute("value"));
        assertEquals("", driver.findElement(By.id("input-password")).getAttribute("value"));
        assertEquals("", driver.findElement(By.id("input-date")).getAttribute("value"));
    }

    
    @Test
    public void numberFieldRejectsLetters() {
        driver.findElement(By.id("input-number")).sendKeys("abc");

        assertEquals("", driver.findElement(By.id("input-number")).getAttribute("value"),
                "Number field must not accept letters");
    }

    
    @Test
    public void numberBoundaryAroundZero() {
        String[] values = { "-1", "0", "1" };

        for (String v : values) {
            // reload the page for each value so the output always starts empty
            driver.get("https://practice.expandtesting.com/inputs");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("input-number")));

            driver.findElement(By.id("input-number")).sendKeys(v);
            driver.findElement(By.id("btn-display-inputs")).click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("output-number")));

            assertTrue(driver.findElement(By.id("output-number")).getText().contains(v));
        }
    }

    
    

    @Test
    public void dateBoundaryAtMonthEnd() {
        driver.findElement(By.id("input-date")).sendKeys("04302026");      // 04/30/2026

        assertEquals("2026-04-30", driver.findElement(By.id("input-date")).getAttribute("value"));
    }
    

    @Test
    public void dateRejectsDayAfterMonthEnd() {
        driver.findElement(By.id("input-date")).sendKeys("04312026");      // 04/31/2026

        assertEquals("", driver.findElement(By.id("input-date")).getAttribute("value"),
                "Browser must reject a non-existing date");
    }
    
    
    

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
