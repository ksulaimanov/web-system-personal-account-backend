package kg.nurtelecom.web_system_personal_account.auth.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import kg.nurtelecom.web_system_personal_account.auth.config.AuthSecurityProperties;
import kg.nurtelecom.web_system_personal_account.auth.security.SessionIdExtractor;
import kg.nurtelecom.web_system_personal_account.auth.security.handler.JsonAuthenticationEntryPoint;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    private final SessionService sessionService;
    private final JsonAuthenticationEntryPoint entryPoint;
    private final SessionIdExtractor sessionIdExtractor;
    private final AuthSecurityProperties authSecurityProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private static final List<String> AUTHENTICATED_PATHS = List.of(
            "/api/auth/change-email/init",
            "/api/auth/change-email/confirm"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        if (isPublicPath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String sessionId = sessionIdExtractor.extractSessionId(request);

        if (sessionId == null) {
            entryPoint.commence(request, response,
                    new SessionInvalidException());
            return;
        }

        Optional<SessionEntry> session = sessionService.getSession(sessionId);

        if (session.isEmpty()) {
            entryPoint.commence(request, response,
                    new SessionInvalidException());
            return;
        }

        SessionEntry entry = session.get();

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        entry.getUserId(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                );

        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        if (isAuthenticatedPath(path)) {
            return false;
        }

        return authSecurityProperties.getPublicPaths()
                .stream()
                .anyMatch(pattern -> pathMatcher
                        .match(pattern, path)
                );
    }

    private boolean isAuthenticatedPath(String path) {
        return AUTHENTICATED_PATHS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private static final class SessionInvalidException
            extends AuthenticationException {

        SessionInvalidException() {
            super("Session invalid");
        }
    }
}