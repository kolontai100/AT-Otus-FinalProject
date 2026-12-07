package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Детальная страница списка желаний: добавление подарков,
 * резервирование и удаление списка.
 */
public class GiftPage {

    private final WebDriver driver;

    private final By addGiftButton = By.xpath("//button[text()='Добавить подарок']");
    private final By modal = By.cssSelector(".modal.show");
    private final By nameInputInModal = By.cssSelector(".modal input[type='text']");
    private final By descriptionInputInModal = By.cssSelector(".modal textarea");
    private final By priceInputInModal = By.cssSelector(".modal input[type='number']");
    private final By storeUrlInputInModal =
            By.cssSelector(".modal input[placeholder='https://example.com/product']");
    private final By imageUrlInputInModal =
            By.cssSelector(".modal input[placeholder='https://example.com/image.jpg']");
    private final By submitButtonInModal = By.cssSelector(".modal button[type='submit']");
    private final By deleteListButton = By.xpath("//button[text()='Удалить список']");

    public GiftPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Открывает детальную страницу списка по его uuid.
     */
    public void open(String baseUrl, String listUuid) {
        driver.get(baseUrl + "/wishlists/" + listUuid);
    }

    /**
     * Открывает модальное окно добавления подарка и ждёт его появления.
     */
    public void openAddModal() {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(addGiftButton));
        driver.findElement(addGiftButton).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(modal));
    }

    /**
     * Нажимает кнопку отправки модального окна добавления подарка.
     */
    public void submitModal() {
        driver.findElement(submitButtonInModal).click();
    }

    /**
     * Проверяет, что модальное окно добавления подарка открыто.
     *
     * @return true, если модальное окно отображается, иначе false
     */
    public boolean isModalDisplayed() {
        return driver.findElement(modal).isDisplayed();
    }

    /**
     * Добавляет подарок через модальное окно. Пустые необязательные
     * поля (цена, ссылки) пропускаются. Дожидается закрытия модального окна.
     */
    public void addGift(String name, String description, String price, String storeUrl, String imageUrl) {
        openAddModal();
        driver.findElement(nameInputInModal).sendKeys(name);
        driver.findElement(descriptionInputInModal).sendKeys(description);
        if (!price.isEmpty()) {
            driver.findElement(priceInputInModal).sendKeys(price);
        }
        if (!storeUrl.isEmpty()) {
            driver.findElement(storeUrlInputInModal).sendKeys(storeUrl);
        }
        if (!imageUrl.isEmpty()) {
            driver.findElement(imageUrlInputInModal).sendKeys(imageUrl);
        }
        submitModal();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.invisibilityOfElementLocated(modal));
    }

    /**
     * Удаляет текущий список кнопкой "Удалить список".
     */
    public void deleteList() {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(deleteListButton));
        driver.findElement(deleteListButton).click();
    }

    /**
     * Возвращает локатор кнопки "Зарезервировать" у подарка с заданным названием.
     */
    public By reserveButton(String giftName) {
        return By.xpath(
                "//div[contains(@class,'card-body')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + giftName + "')]]"
                        + "//button[text()='Зарезервировать']");
    }

    /**
     * Возвращает локатор кнопки "Снять резерв" у подарка с заданным названием.
     */
    public By unreserveButton(String giftName) {
        return By.xpath(
                "//div[contains(@class,'card-body')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + giftName + "')]]"
                        + "//button[text()='Снять резерв']");
    }

    /**
     * Возвращает локатор подписи "Подарок зарезервирован".
     */
    public By reservedMark() {
        return By.xpath("//small[text()='Подарок зарезервирован']");
    }

    /**
     * Резервирует подарок с заданным названием.
     */
    public void reserveGift(String giftName) {
        By button = reserveButton(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(button));
        driver.findElement(button).click();
    }

    /**
     * Снимает резерв с подарка с заданным названием.
     */
    public void unreserveGift(String giftName) {
        By button = unreserveButton(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(button));
        driver.findElement(button).click();
    }

    /**
     * Возвращает локатор карточки подарка по его названию.
     */
    public By giftCard(String name) {
        return By.xpath("//div[contains(@class,'card-title') and contains(text(),'" + name + "')]");
    }

    /**
     * Возвращает локатор элемента, содержащего заданный текст ошибки.
     */
    public By errorText(String text) {
        return By.xpath("//*[contains(normalize-space(.),'" + text + "')]");
    }
}