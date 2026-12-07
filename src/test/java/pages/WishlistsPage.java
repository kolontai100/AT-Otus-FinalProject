package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Страница "Мои списки желаний": создание списков,
 * переход к детальной странице, удаление и выход.
 */
public class WishlistsPage {

    private final WebDriver driver;

    private final By createListButton = By.xpath("//button[text()='Создать новый список']");
    private final By modal = By.cssSelector(".modal.show");
    private final By nameInputInModal = By.cssSelector(".modal input[type='text']");
    private final By descriptionInputInModal = By.cssSelector(".modal textarea");
    private final By submitButtonInModal = By.cssSelector(".modal button[type='submit']");

    public WishlistsPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Открывает страницу списков по базовому адресу стенда.
     */
    public void open(String baseUrl) {
        driver.get(baseUrl + "/wishlists");
    }

    /**
     * Открывает модальное окно создания списка и ждёт его появления.
     */
    public void openCreateModal() {
        driver.findElement(createListButton).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(modal));
    }

    /**
     * Нажимает кнопку отправки модального окна создания списка.
     */
    public void submitModal() {
        driver.findElement(submitButtonInModal).click();
    }

    /**
     * Проверяет, что модальное окно создания списка открыто.
     *
     * @return true, если модальное окно отображается, иначе false
     */
    public boolean isModalDisplayed() {
        return driver.findElement(modal).isDisplayed();
    }

    /**
     * Создаёт список без описания.
     */
    public void createList(String name) {
        createList(name, "");
    }

    /**
     * Создаёт список с описанием. Дожидается закрытия модального окна.
     */
    public void createList(String name, String description) {
        openCreateModal();
        driver.findElement(nameInputInModal).sendKeys(name);
        if (!description.isEmpty()) {
            driver.findElement(descriptionInputInModal).sendKeys(description);
        }
        submitModal();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.invisibilityOfElementLocated(modal));
    }

    /**
     * Возвращает локатор карточки списка по его названию.
     */
    public By listCard(String name) {
        return By.xpath("//div[contains(@class,'card-title') and contains(text(),'" + name + "')]");
    }

    /**
     * Возвращает локатор описания на карточке списка.
     */
    public By listCardDescription(String name, String description) {
        return By.xpath(
                "//div[contains(@class,'card-title') and contains(text(),'" + name + "')]"
                        + "/following-sibling::p[contains(@class,'card-text') and contains(text(),'"
                        + description + "')]");
    }

    /**
     * Открывает детальную страницу списка с заданным названием.
     */
    public void openListDetail(String name) {
        By viewLink = By.xpath(
                "//div[contains(@class,'card')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + name + "')]]"
                        + "//a[contains(@href,'/wishlists/')]");
        driver.findElement(viewLink).click();
    }

    /**
     * Удаляет список с заданным названием кнопкой на его карточке.
     */
    public void deleteList(String name) {
        By deleteButton = By.xpath(
                "//div[contains(@class,'card')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + name + "')]]"
                        + "//button[contains(@class,'btn-danger')]");
        driver.findElement(deleteButton).click();
    }

    /**
     * Выполняет выход из аккаунта ссылкой "Выйти".
     */
    public void logout() {
        driver.findElement(By.xpath("//a[text()='Выйти']")).click();
    }
}