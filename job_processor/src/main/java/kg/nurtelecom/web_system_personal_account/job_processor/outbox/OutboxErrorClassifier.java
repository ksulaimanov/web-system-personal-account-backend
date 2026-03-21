package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingOutboxFailureRules;

public final class OutboxErrorClassifier {

    private OutboxErrorClassifier() {
    }

    public static boolean isPermanent(Throwable throwable) {
        if (throwable == null) {
            return false;
        }
        if (throwable instanceof Exception failureException
                && BillingOutboxFailureRules.isPermanentOutboxFailure(failureException)) {
            return true;
        }
        if (throwable instanceof PermanentOutboxException) {
            return true;
        }
        if (throwable instanceof JiraPermanentException) {
            return true;
        }
        if (throwable instanceof IllegalArgumentException) {
            return true;
        }
        return false;
    }
}
