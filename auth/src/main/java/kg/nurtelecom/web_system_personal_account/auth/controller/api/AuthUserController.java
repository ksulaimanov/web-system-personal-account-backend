package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.*;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.security.SessionIdExtractor;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthFlowService;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionCookieService;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthUserController {

    private final AuthFlowService authFlowService;
    private final SessionService sessionService;
    private final SessionIdExtractor sessionIdExtractor;
    private final SessionCookieService sessionCookieService;

    @PostMapping("/start")
    public ResponseEntity<AuthResult> startAuth(
            @RequestBody @Valid StartAuthRequest request
    ) {
        AuthResult result = authFlowService.initiateAuth(request.phone());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/email")
    public ResponseEntity<AuthResult> sendOtpToEmail(
            @RequestBody @Valid EmailRequest request
    ) {
        AuthResult result = authFlowService.requestEmailOtp(
                request.phone(),
                request.email()
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/telegram")
    public ResponseEntity<AuthResult> sendOtpToTelegram(
            @RequestBody @Valid TelegramRequest request
    ) {
        AuthResult result = authFlowService.requestTelegramOtp(request.phone());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<AuthResult> authenticateByOtp(
            @RequestBody @Valid OtpVerifyRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String ip = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResult result = authFlowService.authenticateByOtp(
                request.phone(),
                request.channel(),
                request.otp(),
                request.email(),
                ip,
                userAgent
        );

        sessionCookieService.addSessionCookie(httpResponse, result.getSessionId());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/login/password")
    public ResponseEntity<AuthResult> authenticateByPassword(
            @RequestBody @Valid PasswordRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String ip = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResult result = authFlowService.authenticateByPassword(
                request.phone(),
                request.password(),
                ip,
                userAgent
        );

        sessionCookieService.addSessionCookie(httpResponse, result.getSessionId());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/password/setup")
    public ResponseEntity<AuthResult> setupPassword(
            @RequestBody @Valid PasswordRequest request
    ) {
        AuthResult result = authFlowService.initializePassword(request.phone(), request.password());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/password/change")
    public ResponseEntity<AuthResult> changePassword(
            @RequestBody @Valid PasswordChangeRequest request, HttpServletRequest httpRequest
    ) {
        String ip = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResult result = authFlowService.changePassword(
                request.phone(),
                request.currentPassword(),
                request.newPassword(),
                ip,
                userAgent
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest request,
            HttpServletResponse httpResponse
    ) {
        String sessionId = sessionIdExtractor.extractSessionId(request);
        sessionService.logout(sessionId);
        sessionCookieService.clearSessionCookie(httpResponse);
        return ResponseEntity.ok().build();
    }
}