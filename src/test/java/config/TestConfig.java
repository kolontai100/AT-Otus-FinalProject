package config;

public class TestConfig {

    private static final TestConfig INSTANCE = new TestConfig();

    private TestConfig() {
    }

    public static TestConfig getInstance() {
        return INSTANCE;
    }

    public String baseUrl() {
        return System.getProperty("base.url", "https://wishlist.otus.kartushin.su");
    }

    public String browser() {
        return System.getProperty("browser", "chrome");
    }

    public String username() {
        return System.getProperty("username");
    }

    public String password() {
        return System.getProperty("password");
    }
}
