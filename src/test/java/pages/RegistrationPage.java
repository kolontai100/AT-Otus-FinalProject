package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Страница регистрации нового пользователя.
 */
public class RegistrationPage {

    private final WebDriver driver;

    private final By usernameInput = By.cssSelector("input[type='text']");
    private final By emailInput = By.cssSelector("input[type='email']");
    private final By passwordInput = By.cssSelector("input[type='password']");
    private final By submitButton = By.cssSelector("button[type='submit']");

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Открывает страницу регистрации по базовому адресу стенда.
     */
    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
    }

    /**
     * Нажимает кнопку отправки формы регистрации.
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
     * Заполняет форму регистрации и отправляет её.
     */
    public void register(String username, String email, String password) {
        driver.findElement(usernameInput).sendKeys(username);
        driver.findElement(emailInput).sendKeys(email);
        driver.findElement(passwordInput).sendKeys(password);
        submit();
    }
}