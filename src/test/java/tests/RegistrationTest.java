package tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.RegistrationPage;

import java.time.Duration;

@DisplayName("Регистрация")
public class RegistrationTest extends BaseTest {

    private static final String PASSWORD = "QATest1234";

    @Test
    @DisplayName("Успешная регистрация открывает экран входа")
    public void successfulRegistrationRedirectsToLogin() {
        String username = "qaui_" + System.currentTimeMillis();
        RegistrationPage page = new RegistrationPage(driver);
        page.open(config.baseUrl());
        page.register(username, username + "@test.ru", PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/login"));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"),
                "После успешной регистрации должен открыться экран входа");
    }

    @Test
    @DisplayName("Регистрация с занятым именем - ошибка")
    public void duplicateUsernameShowsError() {
        String username = "qaui_" + System.currentTimeMillis();
        RegistrationPage page = new RegistrationPage(driver);
        page.open(config.baseUrl());
        page.register(username, username + "@test.ru", PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlContains("/login"));

        page.open(config.baseUrl());
        page.register(username, username + "2@test.ru", PASSWORD);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        page.errorText("Не удалось зарегистрировать пользователя")));

        Assertions.assertTrue(driver.getCurrentUrl().contains("/register"),
                "При занятом имени регистрация не должна выполняться");
    }

    @Test
    @DisplayName("Пустая форма не отправляется")
    public void emptyFormDoesNotSubmit() {
        RegistrationPage page = new RegistrationPage(driver);
        page.open(config.baseUrl());
        page.submit();

        Assertions.assertTrue(driver.getCurrentUrl().contains("/register"),
                "Пустая форма не должна отправляться");
    }

    @Test
    @DisplayName("Регистрация с некорректным email заблокирована")
    public void registrationWithInvalidEmailIsBlocked() {
        String username = "qaui_" + System.currentTimeMillis();
        RegistrationPage page = new RegistrationPage(driver);
        page.open(config.baseUrl());
        page.register(username, username + "@test", PASSWORD);

        Assertions.assertTrue(driver.getCurrentUrl().contains("/register"),
                "Форма с некорректным email не должна отправляться");
    }
}