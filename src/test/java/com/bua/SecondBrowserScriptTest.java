
package com.bua;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;

import static org.junit.jupiter.api.Assertions.*;

public class SecondBrowserScriptTest {

    WebDriver driver;

    @BeforeEach
    public void setUp() {

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void TC01_selectOptionFromDropdown() {

        driver.get("https://the-internet.herokuapp.com/dropdown");

        WebElement dropdown =
                driver.findElement(By.id("dropdown"));

        Select select = new Select(dropdown);

        select.selectByVisibleText("Option 1");

        assertEquals("Option 1",
                select.getFirstSelectedOption().getText());
    }

    @Test
    public void TC02_checkAndUncheckFirstCheckbox() {

        driver.get("https://the-internet.herokuapp.com/checkboxes");

        WebElement checkbox1 =
                driver.findElement(By.xpath("(//input[@type='checkbox'])[1]"));

        checkbox1.click();

        assertTrue(checkbox1.isSelected());

        checkbox1.click();

        assertFalse(checkbox1.isSelected());
    }

    @Test
    public void TC03_checkTwoCheckboxesIndependently() {

        driver.get("https://the-internet.herokuapp.com/checkboxes");

        WebElement checkbox1 =
                driver.findElement(By.xpath("(//input[@type='checkbox'])[1]"));

        WebElement checkbox2 =
                driver.findElement(By.xpath("(//input[@type='checkbox'])[2]"));

        checkbox1.click();

        assertTrue(checkbox1.isSelected());
        assertTrue(checkbox2.isSelected());

        checkbox2.click();

        assertTrue(checkbox1.isSelected());
        assertFalse(checkbox2.isSelected());

        checkbox2.click();

        assertTrue(checkbox1.isSelected());
        assertTrue(checkbox2.isSelected());
    }
}
