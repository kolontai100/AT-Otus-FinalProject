package tests;

import factory.WebDriverFactory;
import enums.WebDriverName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.RegistrationPage;

import java.time.Duration;

public class RegistrationTest {

    private WebDriver driver;
    private static final String BASE_URL = System.getProperty("baseUrl", "https://wishlist.otus.kartushin.su");
    private static final String PASSWORD = "Test1234";

    @BeforeEach
    public void setUp() {
        driver = WebDriverFactory.create(WebDriverName.CHROME.name());
    }

    @AfterEach
    public void tearDown() {
        driver.quit();
    }

    @Test
    public void successfulRegistrationRedirectsToLogin() {
        String username = "qaui_" + System.currentTimeMillis();
        RegistrationPage page = new RegistrationPage(driver);
        page.open(BASE_URL);
        page.register(username, username + "@test.ru", PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "После успешной регистрации должен открыться экран входа");
    }

    @Test
    public void duplicateUsernameShowsError() {
        String username = "qaui_" + System.currentTimeMillis();
        RegistrationPage page = new RegistrationPage(driver);
        page.open(BASE_URL);
        page.register(username, username + "@test.ru", PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login"));

        page.open(BASE_URL);
        page.register(username, username + "2@test.ru", PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'Не удалось зарегистрировать пользователя')]")));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/register"),
                "При занятом имени регистрация не должна выполняться");
    }

    @Test
    public void emptyFormDoesNotSubmit() {
        RegistrationPage page = new RegistrationPage(driver);
        page.open(BASE_URL);
        page.submit();

        Assertions.assertTrue(driver.getCurrentUrl().contains("/register"),
                "Пустая форма не должна отправляться");
    }
}