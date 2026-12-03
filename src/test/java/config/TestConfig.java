package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class TestConfig {

    private static final TestConfig INSTANCE = new TestConfig();

    private final Properties properties = new Properties();

    private TestConfig() {
        try (InputStream is = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (is == null) {
                throw new IllegalStateException("Не найден файл конфигурации: /config.properties");
            }
            properties.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения файла конфигурации", e);
        }
    }

    public static TestConfig getInstance() {
        return INSTANCE;
    }

    private String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public String baseUrl() {
        return get("base.url");
    }

    public String browser() {
        return get("browser");
    }

    public String username() {
        return get("username");
    }

    public String password() {
        return get("password");
    }
}