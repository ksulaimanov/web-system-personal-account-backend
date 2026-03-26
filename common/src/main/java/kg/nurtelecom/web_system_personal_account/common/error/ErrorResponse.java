package kg.nurtelecom.web_system_personal_account.common.error;

import org.slf4j.MDC;

public record ErrorResponse(String code, String message, String traceId) {

    public static final String TRACE_ID_MDC_KEY = "traceId";

    public static String currentTraceId() {
        String value = MDC.get(TRACE_ID_MDC_KEY);
        return value != null ? value : "";
    }
}
