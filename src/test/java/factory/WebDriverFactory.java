package factory;

import enums.WebDriverName;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class WebDriverFactory {

    private static final Logger log = LogManager.getLogger(WebDriverFactory.class);

    public static WebDriver create(String browser) {
        return create(browser, null);
    }

    public static WebDriver create(String browser, MutableCapabilities options) {
        log.info("Создаю браузер: {}", browser);

        WebDriverName name;
        try {
            name = WebDriverName.valueOf(browser.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.error("Неизвестный браузер: {}", browser);
            throw new IllegalArgumentException(
                    "Неизвестный браузер: " + browser + ". Доступны: CHROME, FIREFOX", e);
        }

        return switch (name) {
            case CHROME -> options == null
                    ? new ChromeDriver()
                    : new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> options == null
                    ? new FirefoxDriver()
                    : new FirefoxDriver((FirefoxOptions) options);
        };
    }
}