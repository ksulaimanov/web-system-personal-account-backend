package kg.nurtelecom.web_system_personal_account.auth.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class SessionIdExtractor {

    private static final String SESSION_HEADER = "X-Session-Id";
    private static final String SESSION_COOKIE = "SESSION_ID";

    public String extractSessionId(HttpServletRequest request) {
        String fromHeader = request.getHeader(SESSION_HEADER);
        if (fromHeader != null && !fromHeader.isBlank()) {
            return fromHeader.trim();
        }
        return extractFromCookies(request);
    }

    private String extractFromCookies(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (SESSION_COOKIE.equals(cookie.getName())) {
                String value = cookie.getValue();
                return value != null ? value.trim() : null;
            }
        }
        return null;
    }
}