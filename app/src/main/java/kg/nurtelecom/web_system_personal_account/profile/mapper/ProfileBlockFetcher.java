package kg.nurtelecom.web_system_personal_account.profile.mapper;

import java.util.List;
import java.util.function.Supplier;

import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class ProfileBlockFetcher {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileBlockFetcher.class);

    public <T> T getObjectBlock(String blockName, Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception failure) {
            propagateBillingFailureIfPresent(failure);
            this.logBlockError(blockName, failure);
            return null;
        }
    }

    public <T> List<T> getListBlock(String blockName, Supplier<List<T>> supplier) {
        try {
            List<T> result = supplier.get();
            return result == null ? List.of() : List.copyOf(result);
        } catch (Exception failure) {
            propagateBillingFailureIfPresent(failure);
            this.logBlockError(blockName, failure);
            return List.of();
        }
    }

    private static void propagateBillingFailureIfPresent(Exception failure) {
        if (failure instanceof BillingIntegrationException billingIntegrationFailure) {
            throw billingIntegrationFailure;
        }
        if (failure instanceof BillingBusinessException billingBusinessFailure) {
            throw billingBusinessFailure;
        }
    }

    private void logBlockError(String blockName, Exception failure) {
        String traceId = MDC.get("traceId");

        LOGGER.warn(
                "traceId={} block={} profile block fetch failed, exceptionType={}",
                traceId,
                blockName,
                failure.getClass().getSimpleName()
        );
    }
}