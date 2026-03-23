package kg.nurtelecom.web_system_personal_account.exception;

import jakarta.servlet.http.HttpServletRequest;
import kg.nurtelecom.web_system_personal_account.common.error.ErrorCode;
import kg.nurtelecom.web_system_personal_account.common.error.ErrorResponse;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationErrorCode;
import kg.nurtelecom.web_system_personal_account.common.exception.NotificationException;
import kg.nurtelecom.web_system_personal_account.common.exception.RedisUnavailableException;
import kg.nurtelecom.web_system_personal_account.common.exception.auth.*;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingBusinessException;
import kg.nurtelecom.web_system_personal_account.common.exception.billing.BillingIntegrationException;
import kg.nurtelecom.web_system_personal_account.profile.exception.TariffChangeAlreadyInProgressException;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PSQLException;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final String POSTGRES_UNIQUE_VIOLATION_SQL_STATE = "23505";
    private static final int MAX_CAUSE_CHAIN_DEPTH = 20;

    private String getTraceId() {
        String traceIdValue = MDC.get("traceId");
        if (traceIdValue == null) {
            return "";
        }
        return traceIdValue;
    }

    private String codeString(ErrorCode errorCode) {
        return errorCode.name().toLowerCase();
    }

    private void logError(
            HttpServletRequest request,
            int statusCode,
            ErrorCode errorCode,
            String message,
            Throwable throwable
    ) {
        if (throwable == null) {
            log.warn(
                    "traceId={} method={} uri={} status={} code={} message={}",
                    this.getTraceId(),
                    request.getMethod(),
                    request.getRequestURI(),
                    statusCode,
                    this.codeString(errorCode),
                    message
            );
            return;
        }

        if (errorCode == ErrorCode.INTERNAL_ERROR) {
            log.error(
                    "traceId={} method={} uri={} status={} code={} message={}",
                    this.getTraceId(),
                    request.getMethod(),
                    request.getRequestURI(),
                    statusCode,
                    this.codeString(errorCode),
                    message,
                    throwable
            );
            return;
        }

        log.warn(
                "traceId={} method={} uri={} status={} code={} message={}",
                this.getTraceId(),
                request.getMethod(),
                request.getRequestURI(),
                statusCode,
                this.codeString(errorCode),
                message,
                throwable
        );
    }

    private ErrorResponse buildErrorResponse(ErrorCode code, String message) {
        return new ErrorResponse(this.codeString(code), message, this.getTraceId());
    }

    private ResponseEntity<ErrorResponse> respond(
            HttpServletRequest request,
            HttpStatus status,
            ErrorCode code,
            String message,
            Throwable throwable
    ) {
        ErrorResponse body = this.buildErrorResponse(code, message);
        this.logError(request, status.value(), code, message, throwable);
        return ResponseEntity.status(status).body(body);
    }

    private ResponseEntity<ErrorResponse> respondCode(
            HttpServletRequest request,
            ErrorCode code,
            Throwable throwable
    ) {
        ErrorResponse body = new ErrorResponse(
                code.getCode(),
                code.getMessage(),
                getTraceId()
        );

        logError(
                request,
                code.getStatus().value(),
                code,
                code.getMessage(),
                throwable
        );

        return ResponseEntity.status(code.getStatus()).body(body);
    }

    @ExceptionHandler(NotificationException.class)
    public ResponseEntity<ErrorResponse> handleNotificationException(
            NotificationException exception,
            HttpServletRequest request
    ) {
        NotificationErrorCode notificationErrorCode = exception.getErrorCode();

        if (notificationErrorCode == NotificationErrorCode.TEMPORARILY_UNAVAILABLE) {
            return this.respond(
                    request,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    ErrorCode.SERVICE_UNAVAILABLE,
                    "Сервис временно недоступен",
                    exception
            );
        }

        if (notificationErrorCode == NotificationErrorCode.INVALID_DESTINATION) {
            return this.respond(
                    request,
                    HttpStatus.BAD_REQUEST,
                    ErrorCode.BAD_REQUEST,
                    "Некорректный адрес получателя",
                    exception
            );
        }

        if (notificationErrorCode == NotificationErrorCode.UNSUPPORTED_CHANNEL) {
            return this.respond(
                    request,
                    HttpStatus.BAD_REQUEST,
                    ErrorCode.BAD_REQUEST,
                    "Неподдерживаемый канал отправки",
                    exception
            );
        }

        return this.respond(
                request,
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                "Ошибка отправки уведомления",
                exception
        );
    }

    @ExceptionHandler(TariffChangeAlreadyInProgressException.class)
    public ResponseEntity<ErrorResponse> handleTariffChangeConflict(
            TariffChangeAlreadyInProgressException exception,
            HttpServletRequest request
    ) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            message = TariffChangeAlreadyInProgressException.DEFAULT_MESSAGE;
        }

        return respond(
                request,
                HttpStatus.CONFLICT,
                ErrorCode.CONFLICT,
                message,
                null
        );
    }

    @ExceptionHandler(BillingIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleBillingIntegration(
            BillingIntegrationException billingIntegrationFailure,
            HttpServletRequest httpRequest
    ) {
        HttpStatus responseStatus = BillingIntegrationHttpMapping.resolvePersonalAccountHttpStatus(billingIntegrationFailure);
        ErrorCode errorCode = BillingIntegrationHttpMapping.resolveErrorCode(responseStatus);
        String clientMessage = BillingIntegrationHttpMapping.resolveClientMessage(responseStatus);
        Throwable throwableForLog = billingIntegrationFailure.isLogFullStackTrace() ? billingIntegrationFailure : null;
        return this.respond(httpRequest, responseStatus, errorCode, clientMessage, throwableForLog);
    }

    @ExceptionHandler(BillingBusinessException.class)
    public ResponseEntity<ErrorResponse> handleBillingBusiness(
            BillingBusinessException billingBusinessFailure,
            HttpServletRequest httpRequest
    ) {
        return this.respond(
                httpRequest,
                HttpStatus.CONFLICT,
                ErrorCode.CONFLICT,
                billingBusinessFailure.getOutboxSanitizedMessage(),
                null
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalError(
            Exception exception,
            HttpServletRequest request
    ) {
        return this.respond(
                request,
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_ERROR,
                "Внутренняя ошибка сервера",
                exception
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request
    ) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            message = "Некорректный запрос";
        }

        return this.respond(
                request,
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                message,
                null
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleBadJson(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        return this.respond(
                request,
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                "Некорректное тело запроса",
                null
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String message = this.buildValidationErrorMessage(exception.getBindingResult());

        return this.respond(
                request,
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                message,
                null
        );
    }

    private String buildValidationErrorMessage(BindingResult bindingResult) {
        List<String> messages = new ArrayList<>();

        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            messages.add(fieldError.getField() + ": " + fieldError.getDefaultMessage());
        }

        if (messages.isEmpty()) {
            return "Ошибка валидации";
        }

        return String.join("; ", messages);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            NoHandlerFoundException exception,
            HttpServletRequest request
    ) {
        return this.respond(
                request,
                HttpStatus.NOT_FOUND,
                ErrorCode.NOT_FOUND,
                "Ресурс не найден",
                null
        );
    }

    @ExceptionHandler(RedisUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleRedisUnavailable(
            RedisUnavailableException exception,
            HttpServletRequest request
    ) {
        return this.respond(
                request,
                HttpStatus.SERVICE_UNAVAILABLE,
                ErrorCode.SERVICE_UNAVAILABLE,
                "Сервис временно недоступен",
                exception
        );
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(
            HttpServletRequest request,
            UserNotFoundException ex
    ) {
        return respondCode(request, ErrorCode.NOT_FOUND, null);
    }

    @ExceptionHandler(InvalidPhoneException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPhone(
            HttpServletRequest request,
            InvalidPhoneException ex
    ) {
        return respondCode(request, ErrorCode.INVALID_PHONE, null);
    }

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPassword(
            HttpServletRequest request,
            InvalidPasswordException ex
    ) {
        return respondCode(request, ErrorCode.INVALID_PASSWORD, null);
    }

    @ExceptionHandler(EmailAlreadyUsedException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyUsed(
            HttpServletRequest request,
            EmailAlreadyUsedException ex
    ) {
        return respondCode(request, ErrorCode.EMAIL_ALREADY_USED, null);
    }

    @ExceptionHandler(EmailRequiredException.class)
    public ResponseEntity<ErrorResponse> handleEmailRequired(
            HttpServletRequest request,
            EmailRequiredException ex
    ) {
        return respondCode(request, ErrorCode.EMAIL_REQUIRED, null);
    }

    @ExceptionHandler(TelegramNotLinkedException.class)
    public ResponseEntity<ErrorResponse> handleTelegramNotLinked(
            HttpServletRequest request,
            TelegramNotLinkedException ex
    ) {
        return respondCode(request, ErrorCode.TELEGRAM_NOT_LINKED, null);
    }

    @ExceptionHandler(PasswordAlreadySetException.class)
    public ResponseEntity<ErrorResponse> handlePasswordAlreadySet(
            HttpServletRequest request,
            PasswordAlreadySetException ex
    ) {
        return respondCode(request, ErrorCode.PASSWORD_ALREADY_SET, null);
    }

    @ExceptionHandler(InvalidOtpException.class)
    public ResponseEntity<ErrorResponse> handleInvalidOtp(
            HttpServletRequest request,
            InvalidOtpException ex
    ) {
        return respondCode(request, ex.getErrorCode(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException constraintViolationException,
            HttpServletRequest request
    ) {
        if (isUniqueConstraintViolation(constraintViolationException)) {
            return this.respond(
                    request,
                    HttpStatus.CONFLICT,
                    ErrorCode.CONFLICT,
                    "Конфликт данных: операция уже существует",
                    constraintViolationException
            );
        }

        return this.respond(
                request,
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST,
                "Некорректный запрос",
                constraintViolationException
        );
    }

    private boolean isUniqueConstraintViolation(DataIntegrityViolationException constraintViolationException) {
        String sqlStateValue = resolvePostgresSqlState(constraintViolationException);
        return POSTGRES_UNIQUE_VIOLATION_SQL_STATE.equals(sqlStateValue);
    }

    private String resolvePostgresSqlState(DataIntegrityViolationException constraintViolationException) {
        Throwable errorCause  = constraintViolationException;

        for (int depthIndex = 0; depthIndex < MAX_CAUSE_CHAIN_DEPTH && errorCause != null; depthIndex++) {
            if (errorCause instanceof PSQLException postgresSqlException) {
                return postgresSqlException.getSQLState();
            }
            errorCause = errorCause.getCause();
        }
        return null;
    }
}