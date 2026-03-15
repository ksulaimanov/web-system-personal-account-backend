package kg.nurtelecom.web_system_personal_account.auth.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import kg.nurtelecom.web_system_personal_account.auth.security.SessionIdExtractor;
import kg.nurtelecom.web_system_personal_account.auth.security.handler.JsonAuthenticationEntryPoint;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private static final String ROLE_USER = "ROLE_USER";

    private final SessionService sessionService;
    private final JsonAuthenticationEntryPoint entryPoint;
    private final SessionIdExtractor sessionIdExtractor;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (shouldSkipRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String sessionId = sessionIdExtractor.extractSessionId(request);
        if (sessionId == null || sessionId.isBlank()) {
            sendUnauthorized(request, response);
            return;
        }
        Optional<SessionEntry> sessionOpt = sessionService.getSession(sessionId);
        if (sessionOpt.isEmpty()) {
            sendUnauthorized(request, response);
            return;
        }
        setAuthenticationAndContinue(sessionOpt.get(), request, response, filterChain);
    }

    private boolean shouldSkipRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "/health".equals(path) || path.startsWith("/api/auth/");
    }

    private void setAuthenticationAndContinue(SessionEntry entry,
                                              HttpServletRequest request,
                                              HttpServletResponse response,
                                              FilterChain filterChain) throws IOException, ServletException {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(ROLE_USER));
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(entry.getUserId(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
        filterChain.doFilter(request, response);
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