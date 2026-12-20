package com.bua;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class FileUploadTest {

    private static final String PAGE_URL = "https://practice.expandtesting.com/upload";

    // ---- Locators (verify with Inspect) ----
    private static final By FILE_INPUT = By.id("fileInput");
    private static final By UPLOAD_BTN = By.id("fileSubmit");
    private static final By SUCCESS    = By.xpath("//*[contains(text(),'File Uploaded')]");

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get(PAGE_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(UPLOAD_BTN));
    }

    /** UP-01 | EP: valid class (small file, 1 KB) | Positive */
    @Test
    public void uploadSmallFileSucceeds() throws IOException {
        File file = new File(System.getProperty("java.io.tmpdir"), "upload_1kb.txt");
        Files.write(file.toPath(), new byte[1 * 1024]);
        file.deleteOnExit();

        driver.findElement(FILE_INPUT).sendKeys(file.getAbsolutePath());
        driver.findElement(UPLOAD_BTN).sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS));

        assertTrue(driver.findElement(SUCCESS).isDisplayed());
        assertTrue(driver.getPageSource().contains("upload_1kb.txt"));
    }

    /** UP-02 | EP: invalid class (no file chosen) | Negative */
    @Test
    public void uploadWithoutFileIsNotAccepted() {
        driver.findElement(UPLOAD_BTN).sendKeys(Keys.ENTER);

        // the success message must NOT appear
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        assertThrows(TimeoutException.class,
                () -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS)));
    }

    /** UP-03 | BVA: just below the limit (499 KB) | Boundary */
    @Test
    public void uploadFileJustBelowLimitSucceeds() throws IOException {
        File file = new File(System.getProperty("java.io.tmpdir"), "upload_499kb.txt");
        Files.write(file.toPath(), new byte[499 * 1024]);
        file.deleteOnExit();

        driver.findElement(FILE_INPUT).sendKeys(file.getAbsolutePath());
        driver.findElement(UPLOAD_BTN).sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS));

        assertTrue(driver.findElement(SUCCESS).isDisplayed());
    }

    /** UP-04 | BVA: exactly at the limit (500 KB) - rule says "less than 500KB" | Boundary */
    @Test
    public void uploadFileAtLimitIsRejected() throws IOException {
        File file = new File(System.getProperty("java.io.tmpdir"), "upload_500kb.txt");
        Files.write(file.toPath(), new byte[500 * 1024]);
        file.deleteOnExit();

        driver.findElement(FILE_INPUT).sendKeys(file.getAbsolutePath());
        driver.findElement(UPLOAD_BTN).sendKeys(Keys.ENTER);

        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        assertThrows(TimeoutException.class,
                () -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS)));
    }

    /** UP-05 | BVA: just above the limit (501 KB) | Boundary / Negative */
    @Test
    public void uploadFileAboveLimitIsRejected() throws IOException {
        File file = new File(System.getProperty("java.io.tmpdir"), "upload_501kb.txt");
        Files.write(file.toPath(), new byte[501 * 1024]);
        file.deleteOnExit();

        driver.findElement(FILE_INPUT).sendKeys(file.getAbsolutePath());
        driver.findElement(UPLOAD_BTN).sendKeys(Keys.ENTER);

        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        assertThrows(TimeoutException.class,
                () -> shortWait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS)));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
