package listener;

import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

public class TestListener implements TestWatcher {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void testSuccessful(ExtensionContext context) {
        log.info("Тест ПРОЙДЕН: {}", context.getDisplayName());
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        log.error("Тест ПРОВАЛЕН: {}. Причина: {}", context.getDisplayName(), cause.getMessage(), cause);
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        log.warn("Тест ОТКЛЮЧЁН: {}. Причина: {}", context.getDisplayName(), reason.orElse("не указана"));
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        log.warn("Тест ПРЕРВАН: {}", context.getDisplayName());
    }
}
