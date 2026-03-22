package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingOutboxFailureRules;

public final class OutboxErrorClassifier {

    private OutboxErrorClassifier() {
    }

    public static boolean isPermanent(Throwable throwable) {
        return switch (throwable) {
            case null -> false;
            case Exception failureException when BillingOutboxFailureRules.isPermanentOutboxFailure(failureException) ->
                    true;
            case PermanentOutboxException permanentOutboxException -> true;
            case JiraPermanentException jiraPermanentException -> true;
            case IllegalArgumentException illegalArgumentException -> true;
            default -> false;
        };
    }
}
