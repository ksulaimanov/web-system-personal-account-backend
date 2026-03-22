package kg.nurtelecom.web_system_personal_account.common.exception.billing;

public final class BillingOutboxFailureRules {

    private static final int MAX_CAUSE_CHAIN_DEPTH = 20;

    private BillingOutboxFailureRules() {
    }

    public static boolean isPermanentOutboxFailure(Exception failure) {
        if (failure == null) {
            return false;
        }
        return inspectCauseChain(failure);
    }

    private static boolean inspectCauseChain(Exception failure) {
        Exception currentFailure = failure;
        for (int depth = 0; depth < MAX_CAUSE_CHAIN_DEPTH && currentFailure != null; depth++) {
            if (currentFailure instanceof BillingBusinessException) {
                return true;
            }
            if (currentFailure instanceof BillingIntegrationException billingIntegrationException) {
                return billingIntegrationException.isPermanentOutboxFailure();
            }
            currentFailure = nextExceptionCause(currentFailure);
        }
        return false;
    }

    private static Exception nextExceptionCause(Exception failure) {
        Throwable cause = failure.getCause();
        if (cause instanceof Exception) {
            return (Exception) cause;
        }
        return null;
    }
}