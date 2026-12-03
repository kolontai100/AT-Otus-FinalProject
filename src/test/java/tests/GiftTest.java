package tests;

import enums.WebDriverName;
import factory.WebDriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.GiftPage;
import pages.LoginPage;
import pages.WishlistsPage;

import java.time.Duration;

public class GiftTest {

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
    public void addGiftShowsCard() {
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

        Assertions.assertFalse(driver.findElements(giftPage.giftCard(giftName)).isEmpty(),
                "Созданный подарок должен появиться карточкой на странице списка");

        giftPage.deleteList();
    }

    @Test
    public void addGiftWithEmptyOptionalFieldsShowsError() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        String giftName = "qaui_gift_" + System.currentTimeMillis();
        giftPage.addGift(giftName, "Описание подарка " + giftName, "", "", "");

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        giftPage.errorText("Не удалось добавить подарок")));

        Assertions.assertTrue(driver.findElements(giftPage.giftCard(giftName)).isEmpty(),
                "Подарок без цены и ссылок не должен создаваться");

        wishlistsPage.open(BASE_URL);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));
        wishlistsPage.deleteList(listName);
    }

    @Test
    public void addGiftWithEmptyNameIsBlocked() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        giftPage.openAddModal();
        giftPage.submitModal();

        Assertions.assertTrue(giftPage.isModalDisplayed(),
                "Модалка должна остаться открытой: пустое название не должно проходить");

        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
        giftPage.deleteList();
    }

    @Test
    public void openNonexistentWishlistShowsError() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        wishlistsPage.open(BASE_URL);

        GiftPage giftPage = new GiftPage(driver);
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                giftPage.open(BASE_URL, "00000000-0000-0000-0000-000000000000");
                new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(ExpectedConditions.visibilityOfElementLocated(
                                giftPage.errorText("Ошибка при загрузке списка желаний")));
                return;
            } catch (TimeoutException e) {
                System.out.println("Попытка " + attempt + " не удалась, повторяю");
            }
        }

        throw new IllegalStateException(
                "Страница несуществующего списка не показала ошибку за 3 попытки - вероятно, стенд недоступен");
    }

    @Test
    public void deleteListFromDetailRemovesList() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists();
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        giftPage.deleteList();

        wishlistsPage.open(BASE_URL);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//h2[contains(text(),'Мои списки желаний')]")));

        Assertions.assertTrue(driver.findElements(wishlistsPage.listCard(listName)).isEmpty(),
                "После удаления с детальной страницы списка не должно быть на странице списков");
    }
}