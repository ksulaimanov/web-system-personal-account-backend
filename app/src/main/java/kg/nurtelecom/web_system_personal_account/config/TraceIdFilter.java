package kg.nurtelecom.web_system_personal_account.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String traceId = getOrCreateTraceId(request);
        try {
            MDC.put("traceId", traceId);
            filterChain.doFilter(request, response);
            if (request.getRequestURI().startsWith("/api")) {
                response.setHeader("X-Trace-Id", traceId);
            }
        } finally {
            MDC.clear();
        }
    }

    private String getOrCreateTraceId(HttpServletRequest request) {
        String header = request.getHeader("X-trace-Id");
        if (header != null && Pattern.matches("^[0-9a-f]{32}$", header)) {
            return header;
        }
        String generatedTraceId = UUID.randomUUID().toString().toLowerCase().replaceAll("-", "");
        return generatedTraceId;
    }
}
