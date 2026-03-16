package kg.nurtelecom.web_system_personal_account.profile.service.dashboard;

import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class DashboardBlockFetcher {

    private static final Logger log = LoggerFactory.getLogger(DashboardBlockFetcher.class);

    public <T> T getObjectBlock(String blockName, Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception exception) {
            this.logBlockError(blockName, exception);
            return null;
        }
    }

    public <T> List<T> getListBlock(String blockName, Supplier<List<T>> supplier) {
        try {
            List<T> result = supplier.get();
            return result == null ? List.of() : List.copyOf(result);
        } catch (Exception exception) {
            this.logBlockError(blockName, exception);
            return List.of();
        }
    }

    private void logBlockError(String blockName, Exception exception) {
        String traceId = MDC.get("traceId");

        log.warn(
                "traceId={} block={} dashboard block fetch failed, exceptionType={}",
                traceId,
                blockName,
                exception.getClass().getSimpleName()
        );
    }
}