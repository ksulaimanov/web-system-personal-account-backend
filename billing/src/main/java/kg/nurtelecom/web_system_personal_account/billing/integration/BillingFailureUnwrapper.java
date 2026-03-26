package kg.nurtelecom.web_system_personal_account.billing.integration;

import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.Objects;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationException;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class BillingFailureUnwrapper {

    private static final int MAX_DELEGATING_UNWRAP_DEPTH = 12;

    public static Exception unwrapExecutorStyleWrappers(Exception initialFailure) {
        Objects.requireNonNull(initialFailure, "initialFailure");
        List<Throwable> throwableList = ExceptionUtils.getThrowableList(initialFailure);

        Exception lastException = initialFailure;
        int limit = Math.min(MAX_DELEGATING_UNWRAP_DEPTH, throwableList.size());
        for (int depth = 0; depth < limit; depth++) {
            Throwable throwable = throwableList.get(depth);
            if (!(throwable instanceof Exception exception)) {
                break;
            }

            lastException = exception;
            if (isBillingDomainException(exception)) {
                return exception;
            }
            if (!isExecutorStyleWrapper(exception)) {
                break;
            }
        }
        return lastException;
    }

    private static boolean isBillingDomainException(Exception failure) {
        return failure instanceof BillingIntegrationException || failure instanceof BillingBusinessException;
    }

    private static boolean isExecutorStyleWrapper(Exception failure) {
        return failure instanceof ExecutionException || failure instanceof CompletionException;
    }
}