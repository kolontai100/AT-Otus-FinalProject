package tests;

import enums.WebDriverName;
import factory.WebDriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;
import pages.WishlistsPage;

import java.time.Duration;

public class LoginTest {

    private WebDriver driver;
    private static final String BASE_URL = System.getProperty("baseUrl", "https://wishlist.otus.kartushin.su");
    private static final String USERNAME = System.getProperty("username");
    private static final String PASSWORD = System.getProperty("password");

    @BeforeEach
    public void setUp() {
        if (USERNAME == null || PASSWORD == null) {
            throw new IllegalStateException(
                    "Не заданы учётные данные тестового пользователя. Запусти тесты с параметрами "
                            + "-Dusername=... -Dpassword=...");
        }
        driver = WebDriverFactory.create(WebDriverName.CHROME.name());
    }

    @AfterEach
    public void tearDown() {
        driver.quit();
    }

    @Test
    public void successfulLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(USERNAME, PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/wishlists"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/wishlists"),
                "После входа не открылась страница списков");
    }

    @Test
    public void loginWithWrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(USERNAME, "wrong_password");

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'Неверное имя пользователя или пароль')]")));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "При неверном пароле вход не должен выполняться");
    }

    @Test
    public void logoutReturnsToLoginPage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login(USERNAME, PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/wishlists"));

        WishlistsPage wishlistsPage = new WishlistsPage(driver);
        wishlistsPage.logout();

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/login"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "После выхода пользователь должен вернуться на страницу входа");
    }

    @Test
    public void emptyFormDoesNotSubmit() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.submit();

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "Пустая форма не должна отправляться");
    }
}