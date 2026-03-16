package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthStatus;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.*;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.security.SessionIdExtractor;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthFlowService;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionCookieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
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
        AuthResult result = authFlowService.startAuth(request.phone());

        if (result.getStatus() == AuthStatus.OTP_SENT ||
            result.getStatus() == AuthStatus.NEED_EMAIL ||
            result.getStatus() == AuthStatus.SELECT_METHOD
        ) {
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @PostMapping("/otp/email")
    public ResponseEntity<AuthResult> sendOtpToEmail(
            @RequestBody @Valid EmailRequest request
    ) {
        AuthResult result = authFlowService.sendOtpToEmail(
                request.phone(),
                request.email()
        );

        if (result.getStatus() == AuthStatus.OTP_SENT) {
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @PostMapping("/otp/telegram")
    public ResponseEntity<AuthResult> sendOtpToTelegram(
            @RequestBody @Valid TelegramRequest request
    ) {
        AuthResult result = authFlowService.sendOtpToTelegram(request.phone());

        if (result.getStatus() == AuthStatus.OTP_SENT) {
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<AuthResult> verifyOtp(
            @RequestBody @Valid OtpVerifyRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String ip = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResult result = authFlowService.verifyOtp(
                request.phone(),
                request.channel(),
                request.otp(),
                request.email(),
                ip,
                userAgent
        );

        if (result.getStatus() == AuthStatus.SUCCESS) {
            sessionCookieService.addSessionCookie(httpResponse, result.getSessionId());
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
    }

    @PostMapping("/login/password")
    public ResponseEntity<AuthResult> loginWithPassword(
            @RequestBody @Valid PasswordRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String ip = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");

        AuthResult result = authFlowService.verifyPassword(
                request.phone(),
                request.password(),
                ip,
                userAgent
        );

        if (result.getStatus() == AuthStatus.SUCCESS) {
            sessionCookieService.addSessionCookie(httpResponse, result.getSessionId());
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.UNAUTHORIZED);
    }

    @PostMapping("/password/set")
    public ResponseEntity<AuthResult> setPassword(
            @RequestBody @Valid PasswordRequest request
    ) {
        AuthResult result = authFlowService.setPassword(request.phone(), request.password());

        if (result.getStatus() == AuthStatus.SUCCESS) {
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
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

        if (result.getStatus() == AuthStatus.SUCCESS) {
            return ResponseEntity.ok(result);
        }

        return new ResponseEntity<>(result, HttpStatus.UNAUTHORIZED);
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