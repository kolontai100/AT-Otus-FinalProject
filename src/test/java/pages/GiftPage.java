package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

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

    public void open(String baseUrl, String listUuid) {
        driver.get(baseUrl + "/wishlists/" + listUuid);
    }

    public void openAddModal() {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(addGiftButton));
        driver.findElement(addGiftButton).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(modal));
    }

    public void submitModal() {
        driver.findElement(submitButtonInModal).click();
    }

    public boolean isModalDisplayed() {
        return driver.findElement(modal).isDisplayed();
    }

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

    public void deleteList() {
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(deleteListButton));
        driver.findElement(deleteListButton).click();
    }

    public By reserveButton(String giftName) {
        return By.xpath(
                "//div[contains(@class,'card-body')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + giftName + "')]]"
                        + "//button[text()='Зарезервировать']");
    }

    public By unreserveButton(String giftName) {
        return By.xpath(
                "//div[contains(@class,'card-body')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + giftName + "')]]"
                        + "//button[text()='Снять резерв']");
    }

    public By reservedMark() {
        return By.xpath("//small[text()='Подарок зарезервирован']");
    }

    public void reserveGift(String giftName) {
        By button = reserveButton(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(button));
        driver.findElement(button).click();
    }

    public void unreserveGift(String giftName) {
        By button = unreserveButton(giftName);
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(button));
        driver.findElement(button).click();
    }

    public By giftCard(String name) {
        return By.xpath("//div[contains(@class,'card-title') and contains(text(),'" + name + "')]");
    }

    public By errorText(String text) {
        return By.xpath("//*[contains(normalize-space(.),'" + text + "')]");
    }
}