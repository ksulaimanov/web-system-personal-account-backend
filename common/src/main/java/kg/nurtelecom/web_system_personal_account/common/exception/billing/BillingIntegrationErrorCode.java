package kg.nurtelecom.web_system_personal_account.common.exception.billing;

import lombok.Getter;

@Getter
public enum BillingIntegrationErrorCode {

    TIMEOUT(false),
    NETWORK_ERROR(false),
    BILLING_HTTP_5XX(false),
    BILLING_HTTP_4XX(true),
    UNKNOWN(false);

    private final boolean permanentOutboxFailure;

    BillingIntegrationErrorCode(boolean permanentOutboxFailure) {
        this.permanentOutboxFailure = permanentOutboxFailure;
    }

}
