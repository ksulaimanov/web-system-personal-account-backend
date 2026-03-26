package kg.nurtelecom.web_system_personal_account.common.exception.billing;

public final class BillingOutboxFailureRules {

    private BillingOutboxFailureRules() {
    }

    public static boolean isPermanentOutboxFailure(Exception failure) {
        if (failure == null) {
            return false;
        }

        Exception unwrappedFailure = unwrapExecutorStyleWrappers(failure);
        if (unwrappedFailure instanceof BillingBusinessException) {
            return true;
        }
        if (unwrappedFailure instanceof BillingIntegrationException billingIntegrationException) {
            return billingIntegrationException.isPermanentOutboxFailure();
        }
        return false;
    }

    private static Exception unwrapExecutorStyleWrappers(Exception failure) {
        Exception current = failure;
        int depth = 0;
        final int maxDepth = 12;

        while (current != null && depth < maxDepth) {
            if (current instanceof BillingBusinessException || current instanceof BillingIntegrationException) {
                return current;
            }

            if (!(current instanceof java.util.concurrent.ExecutionException
                    || current instanceof java.util.concurrent.CompletionException)) {
                return current;
            }

            Throwable cause = current.getCause();
            if (!(cause instanceof Exception causeException)) {
                return current;
            }

            current = causeException;
            depth++;
        }

        return current;
    }
}