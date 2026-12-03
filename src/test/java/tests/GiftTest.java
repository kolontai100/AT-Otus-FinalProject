package tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.GiftPage;
import pages.WishlistsPage;

import java.time.Duration;

@DisplayName("Подарки")
public class GiftTest extends BaseTest {

    @Test
    @DisplayName("Добавление подарка - карточка появляется")
    public void addGiftShowsCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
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
    @DisplayName("Подарок без цены и ссылок - ошибка")
    public void addGiftWithEmptyOptionalFieldsShowsError() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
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

        wishlistsPage.open(config.baseUrl());
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));
        wishlistsPage.deleteList(listName);
    }

    @Test
    @DisplayName("Подарок с пустым именем заблокирован")
    public void addGiftWithEmptyNameIsBlocked() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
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
    @DisplayName("Несуществующий список - ошибка загрузки")
    public void openNonexistentWishlistShowsError() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        wishlistsPage.open(config.baseUrl());

        GiftPage giftPage = new GiftPage(driver);
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                giftPage.open(config.baseUrl(), "00000000-0000-0000-0000-000000000000");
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
    @DisplayName("Удаление списка с детальной страницы")
    public void deleteListFromDetailRemovesList() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(listName)));

        wishlistsPage.openListDetail(listName);
        GiftPage giftPage = new GiftPage(driver);
        giftPage.deleteList();

        wishlistsPage.open(config.baseUrl());
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//h2[contains(text(),'Мои списки желаний')]")));

        Assertions.assertTrue(driver.findElements(wishlistsPage.listCard(listName)).isEmpty(),
                "После удаления с детальной страницы списка не должно быть на странице списков");
    }
}