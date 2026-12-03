package tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.GiftPage;
import pages.WishlistsPage;

import java.time.Duration;

@DisplayName("Резервирование")
public class ReserveTest extends BaseTest {

    @Test
    @DisplayName("Резерв подарка - состояние зарезервировано")
    public void reserveGiftShowsReservedState() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        trackCreatedList(listName);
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
    }

    @Test
    @DisplayName("Снятие резерва возвращает кнопку")
    public void unreserveGiftReturnsActionButton() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        trackCreatedList(listName);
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
    }

    @Test
    @DisplayName("Резерв сохраняется после перезагрузки")
    public void reservedStatePersistsAfterReload() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String listName = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(listName);
        trackCreatedList(listName);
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
    }
}
