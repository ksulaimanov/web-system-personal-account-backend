package kg.nurtelecom.web_system_personal_account.auth.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import kg.nurtelecom.web_system_personal_account.auth.security.handler.JsonAuthenticationEntryPoint;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@AllArgsConstructor
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private static final String SESSION_HEADER = "X-Session-Id";
    private static final String SESSION_COOKIE = "SESSION_ID";

    private final SessionService sessionService;
    private final JsonAuthenticationEntryPoint entryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (shouldSkipRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        String sessionId = extractSessionId(request);
        if (sessionId == null || sessionId.isBlank()) {
            sendUnauthorized(request, response);
            return;
        }

        Optional<SessionEntry> sessionOpt = sessionService.getSession(sessionId);
        if (sessionOpt.isEmpty()) {
            sendUnauthorized(request, response);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean shouldSkipRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "/health".equals(path) || path.startsWith("/api/auth/");
    }

    private String extractSessionId(HttpServletRequest request) {
        String fromHeader = request.getHeader(SESSION_HEADER);
        if (fromHeader != null && !fromHeader.isBlank()) {
            return fromHeader.trim();
        }
        return extractSessionIdFromCookies(request);
    }

    private String extractSessionIdFromCookies(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (SESSION_COOKIE.equals(cookie.getName())) {
                String value = cookie.getValue();
                return value != null ? value.trim() : null;
            }
        }
        return null;
    }

    private void sendUnauthorized(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        entryPoint.commence(request, response, new SessionInvalidException());
    }

    private static final class SessionInvalidException extends AuthenticationException {
        SessionInvalidException() {
            super("Session invalid or missing");
        }
    }
}