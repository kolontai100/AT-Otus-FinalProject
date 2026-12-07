package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Страница авторизации приложения.
 */
public class LoginPage {

    private final WebDriver driver;

    private final By usernameInput = By.cssSelector("input[type='text']");
    private final By passwordInput = By.cssSelector("input[type='password']");
    private final By submitButton = By.cssSelector("button[type='submit']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Открывает страницу входа по базовому адресу стенда.
     */
    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
    }

    /**
     * Нажимает кнопку отправки формы входа.
     */
    public void submit() {
        driver.findElement(submitButton).click();
    }

    /**
     * Возвращает локатор элемента, содержащего заданный текст ошибки.
     */
    public By errorText(String text) {
        return By.xpath("//*[contains(normalize-space(.),'" + text + "')]");
    }

    /**
     * Заполняет форму входа и отправляет её.
     */
    public void login(String username, String password) {
        driver.findElement(usernameInput).sendKeys(username);
        driver.findElement(passwordInput).sendKeys(password);
        submit();
    }
}