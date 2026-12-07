package extension;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.opentest4j.TestAbortedException;

public class RetryExtension implements InvocationInterceptor {

    private static final Logger log = LogManager.getLogger(RetryExtension.class);
    private static final int MAX_ATTEMPTS = 2;

    @Override
    public void interceptTestMethod(Invocation<Void> invocation,
                                    ReflectiveInvocationContext<Method> invocationContext,
                                    ExtensionContext extensionContext) throws Throwable {
        Throwable lastFailure = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (attempt == 1) {
                    invocation.proceed();
                } else {
                    invocationContext.getExecutable()
                            .invoke(invocationContext.getTarget().orElse(null),
                                    invocationContext.getArguments().toArray());
                }
                return;
            } catch (InvocationTargetException e) {
                lastFailure = e.getCause();
                if (lastFailure instanceof TestAbortedException) {
                    throw lastFailure;
                }
                if (attempt < MAX_ATTEMPTS) {
                    log.warn("Тест \"{}\" провалился (попытка {} из {}), повторяю",
                            extensionContext.getDisplayName(), attempt, MAX_ATTEMPTS);
                }
            } catch (Throwable t) {
                if (t instanceof TestAbortedException) {
                    throw t;
                }
                lastFailure = t;
                if (attempt < MAX_ATTEMPTS) {
                    log.warn("Тест \"{}\" провалился (попытка {} из {}), повторяю",
                            extensionContext.getDisplayName(), attempt, MAX_ATTEMPTS);
                }
            }
        }
        throw lastFailure;
    }
}
