package kg.nurtelecom.web_system_personal_account.billing.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpConnectTimeoutException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.error.ErrorResponse;
import kg.nurtelecom.web_system_personal_account.common.exception.ClientFacingErrorException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingErrorHandler {

    private static final int MAX_CAUSE_CHAIN_DEPTH = 20;
    private static final String ERROR_BUSINESS_REJECTION = "BILLING_BUSINESS_REJECTION";
    private static final String BILLING_JSON_CODE_DATA_NOT_FOUND = "billing_data_not_found";

    private final ObjectMapper objectMapper;

    private static final List<Class<? extends Exception>> NETWORK_EXCEPTION_TYPES = List.of(
            ResourceAccessException.class,
            ConnectException.class,
            UnknownHostException.class,
            IOException.class
    );

    private static final List<Class<? extends Exception>> TIMEOUT_EXCEPTION_TYPES = List.of(
            TimeoutException.class,
            SocketTimeoutException.class,
            HttpConnectTimeoutException.class
    );

    public RuntimeException mapFailure(String billingOperationName, Exception failure) {
        Objects.requireNonNull(billingOperationName, "billingOperationName");
        Objects.requireNonNull(failure, "failure");
        Exception effectiveFailure = BillingFailureUnwrapper.unwrapExecutorStyleWrappers(failure);
        Objects.requireNonNull(effectiveFailure, "effectiveFailure");
        return mapKnownException(billingOperationName, effectiveFailure);
    }

    private RuntimeException mapKnownException(String billingOperationName, Exception failure) {
        if (failure instanceof BillingIntegrationException e) {
            return e;
        }
        if (failure instanceof BillingBusinessException e) {
            return e;
        }
        if (failure instanceof ClientFacingErrorException clientFacingException) {
            return clientFacingException;
        }
        if (failure instanceof RestClientResponseException e) {
            return fromHttpError(billingOperationName, e);
        }
        if (hasTimeoutInCauseChain(failure)) {
            return fromTimeout(billingOperationName, failure);
        }
        if (isNetworkException(failure)) {
            return fromNetworkOrIo(billingOperationName, failure);
        }
        return fromUnexpected(billingOperationName, failure);
    }

    private boolean isNetworkException(Exception failure) {
        return NETWORK_EXCEPTION_TYPES.stream().anyMatch(type -> type.isInstance(failure));
    }

    private boolean hasTimeoutInCauseChain(Exception failure) {
        Throwable current = failure;
        for (int depth = 0; depth < MAX_CAUSE_CHAIN_DEPTH && current != null; depth++) {
            if (isTimeoutCauseLink(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private boolean isTimeoutCauseLink(Throwable link) {
        return link instanceof Exception chainException && matchesKnownTimeoutType(chainException);
    }

    private boolean matchesKnownTimeoutType(Exception exceptionInChain) {
        return TIMEOUT_EXCEPTION_TYPES.stream()
                .anyMatch(timeoutType -> timeoutType.isInstance(exceptionInChain));
    }

    private RuntimeException fromHttpError(String billingOperationName, RestClientResponseException httpError) {
        Objects.requireNonNull(httpError, "httpError");

        if (httpError.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
            return fromBusinessRejection(billingOperationName, httpError);
        }

        Optional<RuntimeException> billingDomainFailure = tryResolveBillingDomainError(billingOperationName, httpError);
        if (billingDomainFailure.isPresent()) {
            return billingDomainFailure.get();
        }

        boolean is5xx = httpError.getStatusCode().is5xxServerError();
        BillingIntegrationErrorCode errorCode = is5xx ? 
                BillingIntegrationErrorCode.BILLING_HTTP_5XX : 
                BillingIntegrationErrorCode.BILLING_HTTP_4XX;
        int responseHttpStatus = is5xx ? 
                HttpStatus.SERVICE_UNAVAILABLE.value() : 
                HttpStatus.BAD_GATEWAY.value();

        return toIntegrationException(billingOperationName, errorCode, responseHttpStatus, !is5xx, httpError);
    }

    private Optional<String> readBillingCodeFromBody(String rawBody) {
        try {
            return Optional.of(objectMapper.readTree(rawBody).path("code").asText(""));
        } catch (Exception parsingFailure) {
            return Optional.empty();
        }
    }

    private RuntimeException billingDataNotFoundFailure(
        String billingOperationName,
        RestClientResponseException httpError
    ) {
        logFailure(billingOperationName, "BILLING_DOMAIN_" + BILLING_JSON_CODE_DATA_NOT_FOUND, false, httpError);
        return new ClientFacingErrorException(
            ErrorCode.BILLING_DATA_NOT_FOUND,
            ErrorCode.BILLING_DATA_NOT_FOUND.getMessage(),
            httpError
        );
    }

    private Optional<RuntimeException> tryResolveBillingDomainError(
        String billingOperationName,
        RestClientResponseException httpError
    ) {
        if (httpError.getStatusCode().value() != HttpStatus.NOT_FOUND.value()) {
            return Optional.empty();
        }
        String rawBody = httpError.getResponseBodyAsString();
        if (rawBody == null || rawBody.isBlank()) {
            return Optional.empty();
        }
        return readBillingCodeFromBody(rawBody)
                .filter(BILLING_JSON_CODE_DATA_NOT_FOUND::equals)
                .map(ignored -> billingDataNotFoundFailure(billingOperationName, httpError));
    }

    private RuntimeException fromBusinessRejection(
            String billingOperationName,
            RestClientResponseException httpError
    ) {
        logFailure(billingOperationName, ERROR_BUSINESS_REJECTION, false, httpError);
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
        return ErrorResponse.currentTraceId();
    }
}