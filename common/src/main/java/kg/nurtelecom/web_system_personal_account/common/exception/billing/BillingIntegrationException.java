package kg.nurtelecom.web_system_personal_account.common.exception.billing;

import lombok.Getter;

@Getter
public final class BillingIntegrationException extends RuntimeException {

    private static final String MESSAGE_TEMPLATE = "Billing integration failed, operation=%s, code=%s";

    private final String billingOperationName;
    private final BillingIntegrationErrorCode errorCode;
    private final int personalAccountHttpStatus;
    private final boolean logFullStackTrace;

    public BillingIntegrationException(
            String billingOperationName,
            BillingIntegrationErrorCode errorCode,
            int personalAccountHttpStatus,
            Exception cause
    ) {
        super(String.format(MESSAGE_TEMPLATE, billingOperationName, errorCode.name()), cause);
        this.billingOperationName = billingOperationName;
        this.errorCode = errorCode;
        this.personalAccountHttpStatus = personalAccountHttpStatus;
        this.logFullStackTrace = resolveLogFullStackTrace(errorCode);
    }

    public boolean isPermanentOutboxFailure() {
        return errorCode.isPermanentOutboxFailure();
    }

    private static boolean resolveLogFullStackTrace(BillingIntegrationErrorCode integrationErrorCode) {
        return integrationErrorCode != BillingIntegrationErrorCode.BILLING_HTTP_4XX;
    }
}