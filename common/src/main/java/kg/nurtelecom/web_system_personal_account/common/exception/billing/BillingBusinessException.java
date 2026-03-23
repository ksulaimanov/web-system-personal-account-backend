package kg.nurtelecom.web_system_personal_account.common.exception.billing;

import lombok.Getter;

@Getter
public final class BillingBusinessException extends RuntimeException {

    private static final String INTERNAL_MESSAGE_TEMPLATE =
            "Billing business rejection, operation=%s";

    private static final String DEFAULT_OUTBOX_MESSAGE = "Операция отклонена биллингом";

    private final String billingOperationName;
    private final String outboxSanitizedMessage;

    private BillingBusinessException(
            String billingOperationName,
            String outboxSanitizedMessage,
            Exception cause
    ) {
        super(String.format(INTERNAL_MESSAGE_TEMPLATE, billingOperationName), cause);
        this.billingOperationName = billingOperationName;
        this.outboxSanitizedMessage = outboxSanitizedMessage;
    }

    public static BillingBusinessException rejected(String billingOperationName) {
        return new BillingBusinessException(billingOperationName, DEFAULT_OUTBOX_MESSAGE, null);
    }

    public static BillingBusinessException rejected(String billingOperationName, Exception cause) {
        return new BillingBusinessException(billingOperationName, DEFAULT_OUTBOX_MESSAGE, cause);
    }

    public boolean isLogFullStackTrace() {
        return false;
    }
}