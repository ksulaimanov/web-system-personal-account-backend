package kg.nurtelecom.web_system_personal_account.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import kg.nurtelecom.web_system_personal_account.common.error.ErrorResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("^[0-9a-fA-F]{32}$");
    private static final String TRACE_ID_HEADER = "X-Trace-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain
    ) throws ServletException, IOException {
        String traceId = getOrCreateTraceId(request);
        try {
            MDC.put(ErrorResponse.TRACE_ID_MDC_KEY, traceId);
            if (request.getRequestURI().startsWith("/api")) {
                response.setHeader(TRACE_ID_HEADER, traceId);
            }
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(ErrorResponse.TRACE_ID_MDC_KEY);
        }
    }

    private String getOrCreateTraceId(HttpServletRequest request) {
        String header = request.getHeader(TRACE_ID_HEADER);

        if (header != null) {
            String normalized = header.trim().toLowerCase(Locale.ROOT);

            if (TRACE_ID_PATTERN.matcher(normalized).matches()) {
                return normalized;
            }
        }

        return UUID.randomUUID().toString().replace("-", "");
    }
}
