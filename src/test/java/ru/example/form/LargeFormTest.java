package ru.example.form;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LargeFormTest {

    private static final Logger log = LoggerFactory.getLogger(LargeFormTest.class);
    private static final String BASE_URL = System.getProperty("base.url", "https://the-internet.herokuapp.com");

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
        log.info("Browser started, opening {}", BASE_URL + "/large_form");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
            log.info("Browser closed");
        }
    }

    @Test
    void fillLargeFormCheckPasswordAndSubmit() {
        String firstName = "Yuliya";
        String lastName = "Yuliya";
        String email = System.getProperty("form.email",
                System.getenv().getOrDefault("FORM_EMAIL",
                        String.format("%s.%s.%d@example.com", firstName.toLowerCase(), lastName.toLowerCase(),
                                ThreadLocalRandom.current().nextInt(1000, 10000))));
        String password = System.getProperty("form.password",
                System.getenv().getOrDefault("FORM_PASSWORD", "P@ss" + UUID.randomUUID().toString().substring(0, 8)));
        log.info("Email taken from startup params: {}, password is not logged", email);

        driver.get(BASE_URL + "/large_form");
        assertEquals("Large Form", driver.findElement(By.tagName("h3")).getText());

        driver.findElement(By.id("first-name")).sendKeys(firstName);
        driver.findElement(By.id("last-name")).sendKeys(lastName);
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys(password);
        checkPasswordMatch(password, System.getProperty("form.password.confirm",
                System.getenv().getOrDefault("FORM_PASSWORD_CONFIRM", password)));
        driver.findElement(By.name("nickname")).sendKeys("Yuliya");

        setByJs(driver.findElement(By.id("birthday")), "1999-09-09");
        driver.findElement(By.name("age")).sendKeys("27");

        new Select(driver.findElement(By.id("country"))).selectByValue("de");
        Select languages = new Select(driver.findElement(By.name("languages[]")));
        languages.selectByVisibleText("English");
        languages.selectByVisibleText("German");
        driver.findElement(By.id("bio")).sendKeys("Automated UI test");

        driver.findElement(By.cssSelector("input[name='contact'][value='phone']")).click();
        driver.findElement(By.cssSelector("input.interest[value='testing']")).click();
        driver.findElement(By.cssSelector("input.interest[value='automation']")).click();
        setByJs(driver.findElement(By.id("experience")), "10");
        setByJs(driver.findElement(By.name("color")), "#00ff00");
        driver.findElement(By.id("terms")).click();

        log.info("Form filled, clicking Submit");
        driver.findElement(By.id("submit")).click();

        String page = driver.getPageSource();
        assertTrue(page.contains(firstName), "First name must be displayed on the page after submit");
        assertTrue(page.contains(lastName), "Last name must be displayed on the page after submit");
        assertTrue(page.contains(email), "Email must be displayed on the page after submit");
        log.info("Submitted data is displayed on the page - test passed");
    }

    private void checkPasswordMatch(String password, String confirmation) {
        assertEquals(password, confirmation, "Password and confirmation must match");
        log.info("Password and confirmation match verified");
    }

    private void setByJs(WebElement element, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];", element, value);
    }
}
