package kg.nurtelecom.web_system_personal_account.billing.integration;

import java.util.Objects;
import java.util.Optional;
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
        Exception currentFailure = initialFailure;
        for (int depth = 0; depth < MAX_DELEGATING_UNWRAP_DEPTH && currentFailure != null; depth++) {
            if (isBillingDomainException(currentFailure)) {
                return currentFailure;
            }
            Optional<Exception> nextFailure = tryUnwrapSingleExecutorStyleLayer(currentFailure);
            if (nextFailure.isEmpty()) {
                break;
            }
            currentFailure = nextFailure.get();
        }
        return currentFailure;
    }

    private static boolean isBillingDomainException(Exception failure) {
        return failure instanceof BillingIntegrationException || failure instanceof BillingBusinessException;
    }

    private static Optional<Exception> tryUnwrapSingleExecutorStyleLayer(Exception failure) {
        Objects.requireNonNull(failure, "failure");
        if (!isExecutorStyleWrapper(failure)) {
            return Optional.empty();
        }
        Throwable cause = failure.getCause();
        if (cause instanceof Exception causeException) {
            return Optional.of(causeException);
        }
        return Optional.empty();
    }

    private static boolean isExecutorStyleWrapper(Exception failure) {
        return failure instanceof ExecutionException || failure instanceof CompletionException;
    }
}