package tests;

import config.TestConfig;
import factory.WebDriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;
import pages.WishlistsPage;

import java.time.Duration;

import extension.RetryExtension;
import listener.TestListener;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith({TestListener.class, RetryExtension.class})
public abstract class BaseTest {

    protected WebDriver driver;
    protected final TestConfig config = TestConfig.getInstance();

    @BeforeEach
    public void setUp() {
        driver = WebDriverFactory.create(config.browser());
    }

    @AfterEach
    public void tearDown() {
        driver.quit();
    }

    protected WishlistsPage loginAndOpenWishlists(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalStateException(
                    "Не заданы учётные данные тестового пользователя. Запусти тесты с параметрами "
                            + "-Dusername=... -Dpassword=...");
        }
        LoginPage loginPage = new LoginPage(driver);

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                loginPage.open(config.baseUrl());
                loginPage.login(username, password);

                new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(ExpectedConditions.urlContains("/wishlists"));

                return new WishlistsPage(driver);
            } catch (TimeoutException e) {
                System.out.println("Попытка входа " + attempt + " не удалась, повторяю");
            }
        }

        throw new IllegalStateException(
                "Не удалось войти в систему за 3 попытки - вероятно, стенд недоступен");
    }
}