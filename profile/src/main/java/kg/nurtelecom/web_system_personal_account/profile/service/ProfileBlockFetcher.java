package kg.nurtelecom.web_system_personal_account.profile.service;

import kg.nurtelecom.web_system_personal_account.common.error.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Supplier;

@Component
@Slf4j
public class ProfileBlockFetcher {

    public <T> T getObjectBlock(String blockName, Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception exception) {
            logBlockError(blockName, exception);
            return null;
        }
    }

    public <T> List<T> getListBlock(String blockName, Supplier<List<T>> supplier) {
        try {
            List<T> result = supplier.get();
            return result == null ? List.of() : List.copyOf(result);
        } catch (Exception exception) {
            logBlockError(blockName, exception);
            return List.of();
        }
    }

    private void logBlockError(String blockName, Exception exception) {
        String traceId = ErrorResponse.currentTraceId();

        log.warn(
                "traceId={} block={} dashboard block fetch failed, exceptionType={} message={}",
                traceId,
                blockName,
                exception.getClass().getSimpleName(),
                exception.getMessage()
        );
    }
}
