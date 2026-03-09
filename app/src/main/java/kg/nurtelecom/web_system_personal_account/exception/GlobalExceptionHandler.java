package kg.nurtelecom.web_system_personal_account.exception;

import jakarta.servlet.http.HttpServletRequest;
import kg.nurtelecom.web_system_personal_account.common.exception.RedisUnavailableException;
import kg.nurtelecom.web_system_personal_account.common.exception.UserNotFoundException;
import kg.nurtelecom.web_system_personal_account.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    private void logError(HttpServletRequest request, int statusCode, ErrorCode errorCode,
                          String message, Throwable throwable) {
        String logMessage = "traceId=" + getTraceId()
                + " method=" + request.getMethod()
                + " uri=" + request.getRequestURI()
                + " status=" + statusCode
                + " code=" + codeString(errorCode)
                + " message=" + message;

        if (errorCode == ErrorCode.INTERNAL_ERROR && throwable != null) {
            log.error(logMessage, throwable);
        } else if (errorCode == ErrorCode.VALIDATION_ERROR) {
            log.debug(logMessage);
        } else {
            log.warn(logMessage);
        }
    }
    private ErrorResponse buildErrorResponse(ErrorCode code, String message) {
        return new ErrorResponse(codeString(code), message, getTraceId());
    }

    private ResponseEntity<ErrorResponse> respond(HttpServletRequest request, HttpStatus status,
                                                  ErrorCode code, String message, Throwable t) {
        ErrorResponse body = buildErrorResponse(code, message);
        logError(request, status.value(), code, message, t);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalError(Exception ex, HttpServletRequest request) {
        return respond(request, HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                "Внутренняя ошибка сервера", ex);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException exception,
                                                               HttpServletRequest request) {
        String message = exception.getMessage();
        if (message == null) {
            message = "Некорректный запрос";
        }
        return respond(request, HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST, message, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleBadJson(HttpMessageNotReadableException exception,
                                                       HttpServletRequest request) {
        return respond(request, HttpStatus.BAD_REQUEST, ErrorCode.BAD_REQUEST,
                "Некорректное тело запроса", null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception,
                                                          HttpServletRequest request) {
        String message = buildValidationErrorMessage(exception.getBindingResult());
        return respond(request, HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, message, null);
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
    public ResponseEntity<ErrorResponse> handleNotFound(NoHandlerFoundException exception,
                                                        HttpServletRequest request) {
        return respond(request, HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, "Ресурс не найден", null);
    }

    @ExceptionHandler(RedisUnavailableException.class)
    public ResponseEntity<Map<String, String>> redisUnavailable() {
        Map<String, String> body = Map.of(
                "code", "temporarily_unavailable"
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(body);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFound(UserNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }
}
