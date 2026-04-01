package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.auth.payload.ClientInfo;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.ChangeEmailConfirmRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.ChangeEmailInitRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.EmailRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.OtpVerifyRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.PasswordChangeRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.PasswordRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.StartAuthRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.TelegramRequest;
import kg.nurtelecom.web_system_personal_account.auth.security.AuthenticatedUserProvider;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.security.SessionIdExtractor;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthFlowService;
import kg.nurtelecom.web_system_personal_account.auth.service.ClientInfoExtractorService;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionCookieService;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
import kg.nurtelecom.web_system_personal_account.settings.payload.request.ConfirmEmailChangeRequest;
import kg.nurtelecom.web_system_personal_account.settings.payload.request.InitEmailChangeRequest;
import kg.nurtelecom.web_system_personal_account.settings.service.ChangeEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthUserController {

    private final AuthFlowService authFlowService;
    private final SessionService sessionService;
    private final SessionIdExtractor sessionIdExtractor;
    private final SessionCookieService sessionCookieService;
    private final ClientInfoExtractorService clientInfoExtractorService;
    private final ChangeEmailService changeEmailService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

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
            @RequestHeader(value = "X-Forwarded-For", required = false) String forwardedFor,
            @RequestHeader(value = "X-Real-IP", required = false) String realIp,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        ClientInfo clientInfo = clientInfoExtractorService.extract(forwardedFor, realIp, userAgent, httpRequest);
        AuthResult result = authFlowService.authenticateByOtp(
                request.phone(),
                request.channel(),
                request.otp(),
                request.email(),
                clientInfo
        );

        sessionCookieService.addSessionCookie(httpResponse, result.getSessionId());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login/password")
    public ResponseEntity<AuthResult> authenticateByPassword(
            @RequestBody @Valid PasswordRequest request,
            @RequestHeader(value = "X-Forwarded-For", required = false) String forwardedFor,
            @RequestHeader(value = "X-Real-IP", required = false) String realIp,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        ClientInfo clientInfo = clientInfoExtractorService.extract(forwardedFor, realIp, userAgent, httpRequest);

        AuthResult result = authFlowService.authenticateByPassword(
                request.phone(),
                request.password(),
                clientInfo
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
            @RequestBody @Valid PasswordChangeRequest request,
            @RequestHeader(value = "X-Forwarded-For", required = false) String forwardedFor,
            @RequestHeader(value = "X-Real-IP", required = false) String realIp,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            HttpServletRequest httpRequest
    ) {
        ClientInfo clientInfo = clientInfoExtractorService.extract(forwardedFor, realIp, userAgent, httpRequest);
        AuthResult result = authFlowService.changePassword(
                request.phone(),
                request.currentPassword(),
                request.newPassword(),
                clientInfo
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/change-email/init")
    public ResponseEntity<Map<String, Object>> initEmailChange(
            @RequestBody @Valid ChangeEmailInitRequest request
    ) {
        InitEmailChangeRequest command = new InitEmailChangeRequest(
                authenticatedUserProvider.getUserId(),
                request.currentPassword(),
                request.newEmail()
        );
        changeEmailService.initEmailChange(command);
        return ResponseEntity.ok(Map.of());
    }

    @PostMapping("/change-email/confirm")
    public ResponseEntity<Map<String, Object>> confirmEmailChange(
            @RequestBody @Valid ChangeEmailConfirmRequest request
    ) {
        ConfirmEmailChangeRequest command = new ConfirmEmailChangeRequest(
                authenticatedUserProvider.getUserId(),
                request.newEmail(),
                request.otp()
        );
        changeEmailService.confirmEmailChange(command);
        return ResponseEntity.ok(Map.of());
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