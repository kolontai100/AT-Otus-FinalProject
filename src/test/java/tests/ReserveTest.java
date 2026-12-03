package tests;

import enums.WebDriverName;
import factory.WebDriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.GiftPage;
import pages.LoginPage;
import pages.WishlistsPage;

import java.time.Duration;

public class ReserveTest {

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
    public void reserveGiftShowsReservedState() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        String giftName = "qaui_gift_" + System.currentTimeMillis();
        giftPage.addGift(giftName, "Описание подарка " + giftName, "100",
                "https://example.com", "https://example.com/i.jpg");
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.giftCard(giftName)));

        giftPage.reserveGift(giftName);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.reservedMark()));

        Assertions.assertFalse(driver.findElements(giftPage.unreserveButton(giftName)).isEmpty(),
                "После резервирования кнопка должна смениться на Снять резерв");

        giftPage.deleteList();
    }

    @Test
    public void unreserveGiftReturnsActionButton() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        String giftName = "qaui_gift_" + System.currentTimeMillis();
        giftPage.addGift(giftName, "Описание подарка " + giftName, "100",
                "https://example.com", "https://example.com/i.jpg");
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.giftCard(giftName)));

        giftPage.reserveGift(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.reservedMark()));

        giftPage.unreserveGift(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.reserveButton(giftName)));

        Assertions.assertTrue(driver.findElements(giftPage.reservedMark()).isEmpty(),
                "После снятия резерва подпись о резерве должна исчезнуть");

        giftPage.deleteList();
    }

    @Test
    public void reservedStatePersistsAfterReload() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        String giftName = "qaui_gift_" + System.currentTimeMillis();
        giftPage.addGift(giftName, "Описание подарка " + giftName, "100",
                "https://example.com", "https://example.com/i.jpg");
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.giftCard(giftName)));

        giftPage.reserveGift(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.reservedMark()));

        driver.navigate().refresh();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(giftPage.reservedMark()));

        Assertions.assertFalse(driver.findElements(giftPage.unreserveButton(giftName)).isEmpty(),
                "После перезагрузки страницы резерв должен сохраниться");

        giftPage.deleteList();
    }
}