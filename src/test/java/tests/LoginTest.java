package tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;
import pages.WishlistsPage;

import java.time.Duration;

@DisplayName("Авторизация")
public class LoginTest extends BaseTest {

    @Test
    @DisplayName("Успешный вход зарегистрированного пользователя")
    public void successfulLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(config.baseUrl());
        loginPage.login(config.username(), config.password());

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/wishlists"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/wishlists"),
                "После входа не открылась страница списков");
    }

    @Test
    @DisplayName("Вход под несуществующим пользователем")
    public void loginWithNonExistentUserShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(config.baseUrl());
        loginPage.login("nosuchuser_" + System.currentTimeMillis(), "wrong_password");

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        loginPage.errorText("Неверное имя пользователя или пароль")));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "При входе несуществующего пользователя вход не должен выполняться");
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    public void loginWithWrongPasswordShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(config.baseUrl());
        loginPage.login(config.username(), "wrong_password");

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        loginPage.errorText("Неверное имя пользователя или пароль")));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "При неверном пароле вход не должен выполняться");
    }

    @Test
    @DisplayName("Выход с аккаунта")
    public void logoutReturnsToLoginPage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(config.baseUrl());
        loginPage.login(config.username(), config.password());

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
    @DisplayName("Отправка пустой формы авторизации")
    public void emptyFormDoesNotSubmit() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(config.baseUrl());
        loginPage.submit();

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "После отправки пустой формы пользователь должен остаться на странице входа");
    }
}