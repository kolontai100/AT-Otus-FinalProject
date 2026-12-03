package tests;

import config.TestConfig;
import factory.WebDriverFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    protected WebDriver driver;
    protected final TestConfig config = TestConfig.getInstance();

    private String createdListName;

    @BeforeEach
    public void setUp() {
        driver = WebDriverFactory.create(config.browser());
    }

    @AfterEach
    public void tearDown() {
        if (createdListName != null) {
            deleteCreatedListQuietly();
            createdListName = null;
        }
        driver.quit();
    }

    protected void trackCreatedList(String name) {
        createdListName = name;
    }

    private void deleteCreatedListQuietly() {
        try {
            WishlistsPage wishlistsPage = new WishlistsPage(driver);
            wishlistsPage.open(config.baseUrl());
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            wishlistsPage.listCard(createdListName)));
            wishlistsPage.deleteList(createdListName);
            log.info("Постусловие: удалён тестовый список «{}»", createdListName);
        } catch (TimeoutException e) {
            log.info("Постусловие: список «{}» уже удалён, чистить нечего", createdListName);
        } catch (Exception e) {
            log.warn("Постусловие: не удалось удалить тестовый список «{}»: {}",
                    createdListName, e.getMessage());
        }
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