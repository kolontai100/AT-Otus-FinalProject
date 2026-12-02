package tests;

import enums.WebDriverName;
import factory.WebDriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;
import pages.WishlistsPage;
import org.openqa.selenium.TimeoutException;
import java.time.Duration;

public class WishlistTest {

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

    private WishlistsPage loginAndOpenWishlists() {
        LoginPage loginPage = new LoginPage(driver);

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                loginPage.open(BASE_URL);
                loginPage.login(USERNAME, PASSWORD);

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

    @Test
    public void createListShowsCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String name = "qaui_" + System.currentTimeMillis();

        wishlistsPage.createList(name);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(name)));

        Assertions.assertFalse(driver.findElements(wishlistsPage.listCard(name)).isEmpty(),
                "Созданный список должен появиться карточкой на странице списков");
    }

    @Test
    public void createListWithDescriptionShowsDescriptionOnCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String name = "qaui_" + System.currentTimeMillis();
        String description = "Описание списка " + name;

        wishlistsPage.createList(name, description);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        wishlistsPage.listCardDescription(name, description)));

        Assertions.assertFalse(driver.findElements(
                        wishlistsPage.listCardDescription(name, description)).isEmpty(),
                "Описание должно отображаться на карточке созданного списка");
    }

    @Test
    public void createListWithEmptyNameIsBlocked() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();

        wishlistsPage.openCreateModal();
        wishlistsPage.submitModal();

        Assertions.assertTrue(wishlistsPage.isModalDisplayed(),
                "Модалка должна остаться открытой: пустое название не должно проходить");
    }

    @Test
    public void deleteListRemovesCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String name = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(name);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(name)));

        wishlistsPage.deleteList(name);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(wishlistsPage.listCard(name)));

        Assertions.assertTrue(driver.findElements(wishlistsPage.listCard(name)).isEmpty(),
                "После удаления карточка списка должна исчезнуть");
    }

}