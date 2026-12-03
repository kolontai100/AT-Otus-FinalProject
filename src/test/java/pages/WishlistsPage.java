package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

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

    public void open(String baseUrl) {
        driver.get(baseUrl + "/wishlists");
    }

    public void openCreateModal() {
        driver.findElement(createListButton).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(modal));
    }

    public void submitModal() {
        driver.findElement(submitButtonInModal).click();
    }

    public boolean isModalDisplayed() {
        return driver.findElement(modal).isDisplayed();
    }

    public void createList(String name) {
        createList(name, "");
    }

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

    public By listCard(String name) {
        return By.xpath("//div[contains(@class,'card-title') and contains(text(),'" + name + "')]");
    }

    public By listCardDescription(String name, String description) {
        return By.xpath(
                "//div[contains(@class,'card-title') and contains(text(),'" + name + "')]"
                        + "/following-sibling::p[contains(@class,'card-text') and contains(text(),'"
                        + description + "')]");
    }

    public void openListDetail(String name) {
        By viewLink = By.xpath(
                "//div[contains(@class,'card')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + name + "')]]"
                        + "//a[contains(@href,'/wishlists/')]");
        driver.findElement(viewLink).click();
    }

    public void deleteList(String name) {
        By deleteButton = By.xpath(
                "//div[contains(@class,'card')][.//div[contains(@class,'card-title')"
                        + " and contains(text(),'" + name + "')]]"
                        + "//button[contains(@class,'btn-danger')]");
        driver.findElement(deleteButton).click();
    }

    public void logout() {
        driver.findElement(By.xpath("//a[text()='Выйти']")).click();
    }
}