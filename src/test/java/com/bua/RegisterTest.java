package com.bua;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Random;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class RegisterTest {

    private static final String URL = "https://practice.expandtesting.com/register";
    private static final String SUCCESS = "Successfully registered, you can log in now.";

    // Locators: لو فيه واحد غلط، صلحه هنا بس
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By CONFIRM = By.id("confirmPassword");
    private static final By REGISTER_BTN = By.cssSelector("button[type='submit']");
    private static final By MESSAGE = By.id("flash");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(URL);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // اسم عشوائي: حروف صغيرة وأرقام بس، بالطول المطلوب
    private String randomName(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyz0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    // يملأ الفورم ويدوس Register ويرجع نص الرسالة
    private String register(String user, String pass, String confirm) {
        driver.findElement(USERNAME).sendKeys(user);
        driver.findElement(PASSWORD).sendKeys(pass);
        driver.findElement(CONFIRM).sendKeys(confirm, Keys.ENTER);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(MESSAGE)).getText();
    }


    @Test
    @DisplayName("TC-01: Register with valid data")
    void tc01_validRegistration() {
        String message = register(randomName(10), "abc123", "abc123");
        assertTrue(message.contains(SUCCESS), "Actual message: " + message);
    }

    @Test
    @DisplayName("TC-04: Username already taken")
    void tc04o_duplicateUsername() {
        String user = randomName(10);
        register(user, "abc123", "abc123");   // أول مرة: ينجح

        driver.get(URL);                      // نرجع للفورم
        String message = register(user, "abc123", "abc123");
        assertTrue(message.contains("Username is already taken."), "Actual message: " + message);
    }

    @Test
    @DisplayName("TC-05: Username below minimum (2 chars)")
    void tc05_usernameBelowMinimum() {
        String message = register(randomName(2), "abc123", "abc123");
        assertTrue(message.contains("Username must be at least 3 characters long"),
                "Actual message: " + message);
    }

    @Test
    @DisplayName("TC-06: Username at minimum (3 chars)")
    void tc06_usernameAtMinimum() {
        String message = register(randomName(3), "abc123", "abc123");
        assertTrue(message.contains(SUCCESS), "Actual message: " + message);
    }
}

