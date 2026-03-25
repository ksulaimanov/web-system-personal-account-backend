package kg.nurtelecom.web_system_personal_account.billing.integration;

import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
public class BillingErrorHandler {

    private static final String ERROR_BUSINESS_REJECTION = "BILLING_BUSINESS_REJECTION";

    public RuntimeException mapFailure(String billingOperationName, Exception failure) {
        Objects.requireNonNull(billingOperationName, "billingOperationName");
        Objects.requireNonNull(failure, "failure");
        Exception effectiveFailure = BillingFailureUnwrapper.unwrapExecutorStyleWrappers(failure);
        Objects.requireNonNull(effectiveFailure, "effectiveFailure");
        return mapKnownException(billingOperationName, effectiveFailure);
    }

    private RuntimeException mapKnownException(String billingOperationName, Exception failure) {
        return switch (failure) {
            case BillingIntegrationException billingIntegrationFailure -> billingIntegrationFailure;
            case BillingBusinessException billingBusinessFailure -> billingBusinessFailure;
            case RestClientResponseException billingHttpFailure ->
                    fromHttpError(billingOperationName, billingHttpFailure);
            case ResourceAccessException billingResourceAccessFailure ->
                    fromNetworkOrIo(billingOperationName, billingResourceAccessFailure);
            case TimeoutException billingTimeoutFailure -> fromTimeout(billingOperationName, billingTimeoutFailure);
            case SocketTimeoutException billingSocketTimeoutFailure ->
                    fromTimeout(billingOperationName, billingSocketTimeoutFailure);
            case ConnectException billingConnectFailure -> fromNetworkOrIo(billingOperationName, billingConnectFailure);
            case UnknownHostException billingUnknownHostFailure ->
                    fromNetworkOrIo(billingOperationName, billingUnknownHostFailure);
            case IOException billingIoFailure -> fromNetworkOrIo(billingOperationName, billingIoFailure);
            default -> fromUnexpected(billingOperationName, failure);
        };
    }

    private RuntimeException fromHttpError(String billingOperationName, RestClientResponseException httpError) {
        Objects.requireNonNull(httpError, "httpError");
        int responseStatusCode = httpError.getStatusCode().value();
        if (responseStatusCode == HttpStatus.CONFLICT.value()) {
            return fromBusinessRejection(billingOperationName, httpError);
        }
        if (responseStatusCode >= HttpStatus.INTERNAL_SERVER_ERROR.value()) {
            return toIntegrationException(
                    billingOperationName,
                    BillingIntegrationErrorCode.BILLING_HTTP_5XX,
                    HttpStatus.SERVICE_UNAVAILABLE.value(),
                    false,
                    httpError
            );
        }
        return toIntegrationException(
                billingOperationName,
                BillingIntegrationErrorCode.BILLING_HTTP_4XX,
                HttpStatus.BAD_GATEWAY.value(),
                true,
                httpError
        );
    }

    private RuntimeException fromBusinessRejection(
            String billingOperationName,
            RestClientResponseException httpError
    ) {
        log.warn(
                "traceId={} operation={} error={}",
                this.readTraceId(),
                billingOperationName,
                ERROR_BUSINESS_REJECTION
        );
        return BillingBusinessException.rejected(billingOperationName, httpError);
    }

    private RuntimeException fromTimeout(String billingOperationName, Exception cause) {
        Objects.requireNonNull(cause, "cause");
        return toIntegrationException(
                billingOperationName,
                BillingIntegrationErrorCode.TIMEOUT,
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                false,
                cause
        );
    }

    private RuntimeException fromNetworkOrIo(String billingOperationName, Exception cause) {
        Objects.requireNonNull(cause, "cause");
        return toIntegrationException(
                billingOperationName,
                BillingIntegrationErrorCode.NETWORK_ERROR,
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                true,
                cause
        );
    }

    private RuntimeException fromUnexpected(String billingOperationName, Exception cause) {
        Objects.requireNonNull(cause, "cause");
        return toIntegrationException(
                billingOperationName,
                BillingIntegrationErrorCode.UNKNOWN,
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                true,
                cause
        );
    }

    private BillingIntegrationException toIntegrationException(
            String billingOperationName,
            BillingIntegrationErrorCode integrationErrorCode,
            int personalAccountHttpStatus,
            boolean logAtErrorLevel,
            Exception cause
    ) {
        Objects.requireNonNull(integrationErrorCode, "integrationErrorCode");
        Objects.requireNonNull(cause, "cause");
        logFailure(billingOperationName, integrationErrorCode.name(), logAtErrorLevel, cause);
        return new BillingIntegrationException(
                billingOperationName,
                integrationErrorCode,
                personalAccountHttpStatus,
                cause
        );
    }

    private void logFailure(
            String billingOperationName,
            String integrationErrorCodeName,
            boolean logAtErrorLevel,
            Exception cause
    ) {
        Objects.requireNonNull(integrationErrorCodeName, "integrationErrorCodeName");
        Objects.requireNonNull(cause, "cause");
        String traceId = this.readTraceId();
        String failureType = cause.getClass().getSimpleName();
        String sanitizedMessage = sanitizeMessage(cause);
        if (logAtErrorLevel) {
            log.error(
                    "traceId={} operation={} error={} failureType={} failureMessage={}",
                    traceId,
                    billingOperationName,
                    integrationErrorCodeName,
                    failureType,
                    sanitizedMessage
            );
        } else {
            log.warn(
                    "traceId={} operation={} error={} failureType={} failureMessage={}",
                    traceId,
                    billingOperationName,
                    integrationErrorCodeName,
                    failureType,
                    sanitizedMessage
            );
        }
    }

    private String sanitizeMessage(Exception cause) {
        String message = cause.getMessage();
        if (message == null || message.isBlank()) {
            return "";
        }
        if (cause instanceof RestClientResponseException restClientResponseException) {
            return "status=%s statusText=%s".formatted(
                    restClientResponseException.getStatusCode().value(),
                    restClientResponseException.getStatusText()
            );
        }
        return message;
    }

    private String readTraceId() {
        String traceIdValue = MDC.get("traceId");
        if (traceIdValue == null) {
            return "";
        }
        return traceIdValue;
    }
}