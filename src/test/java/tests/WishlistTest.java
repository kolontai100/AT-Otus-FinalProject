package tests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.GiftPage;
import pages.WishlistsPage;

import java.time.Duration;

@DisplayName("Списки желаний")
public class WishlistTest extends BaseTest {

    @Test
    @DisplayName("Создание списка с обязательными полями")
    public void createListShowsCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String name = "qaui_" + System.currentTimeMillis();

        wishlistsPage.createList(name);
        trackCreatedList(name);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(name)));

        Assertions.assertFalse(driver.findElements(wishlistsPage.listCard(name)).isEmpty(),
                "Созданный список должен появиться карточкой на странице списков");
    }

    @Test
    @DisplayName("Создание списка с описанием")
    public void createListWithDescriptionShowsDescriptionOnCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String name = "qaui_" + System.currentTimeMillis();
        String description = "Описание списка " + name;

        wishlistsPage.createList(name, description);
        trackCreatedList(name);

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        wishlistsPage.listCardDescription(name, description)));

        Assertions.assertFalse(driver.findElements(
                        wishlistsPage.listCardDescription(name, description)).isEmpty(),
                "Описание должно отображаться на карточке созданного списка");
    }

    @Test
    @DisplayName("Создание списка с пустым именем")
    public void createListWithEmptyNameIsBlocked() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());

        wishlistsPage.openCreateModal();
        wishlistsPage.submitModal();

        Assertions.assertTrue(wishlistsPage.isModalDisplayed(),
                "Модалка должна остаться открытой: пустое название не должно проходить");
    }

    @Test
    @DisplayName("Удаление списка на странице Мои списки желаний")
    public void deleteListRemovesCard() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String name = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(name);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(name)));

        wishlistsPage.deleteList(name);

        wait.until(ExpectedConditions.invisibilityOfElementLocated(wishlistsPage.listCard(name)));

        Assertions.assertTrue(driver.findElements(wishlistsPage.listCard(name)).isEmpty(),
                "После удаления карточка списка должна исчезнуть");
    }

    @Test
    @DisplayName("Удаление открытого списка")
    public void deleteOpenedList() {
        WishlistsPage wishlistsPage = loginAndOpenWishlists(config.username(), config.password());
        String name = "qaui_" + System.currentTimeMillis();
        wishlistsPage.createList(name);
        trackCreatedList(name);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(wishlistsPage.listCard(name)));

        wishlistsPage.openListDetail(name);
        GiftPage giftPage = new GiftPage(driver);
        giftPage.deleteList();

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.urlToBe(config.baseUrl() + "/wishlists"));

        Assertions.assertEquals(config.baseUrl() + "/wishlists", driver.getCurrentUrl(),
                "После удаления списка пользователь должен вернуться на страницу списков");
    }
}