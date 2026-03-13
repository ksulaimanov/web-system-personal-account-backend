package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.*;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthFlowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthUserController {

    private final AuthFlowService authFlowService;

    public AuthUserController(AuthFlowService authFlowService) {
        this.authFlowService = authFlowService;
    }

    @PostMapping("/start")
    public ResponseEntity<AuthResult> startAuth(
            @RequestBody @Valid StartAuthRequest request
    ) {
        AuthResult result = authFlowService.startAuth(request.phone());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/email")
    public ResponseEntity<AuthResult> sendOtpToEmail(
            @RequestBody @Valid RegistrationRequest request
    ) {
        AuthResult result = authFlowService.sendOtpToEmail(request.phone(), request.email());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/telegram")
    public ResponseEntity<AuthResult> sendOtpToTelegram(
            @RequestBody @Valid OtpRequest request
    ) {
        AuthResult result = authFlowService.sendOtpToTelegram(request.phone(), request.channel());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<AuthResult> verifyOtp(
            @RequestBody @Valid OtpVerifyRequest request
    ) {
        AuthResult result = authFlowService.verifyOtp(
                request.phone(),
                request.channel(),
                request.otp(),
                request.email()
        );
        return ResponseEntity.ok(result);
    }

    @PostMapping("/login/password")
    public ResponseEntity<AuthResult> loginWithPassword(
            @RequestBody @Valid PasswordRequest request
    ) {
        AuthResult result = authFlowService.verifyPassword(request.phone(), request.password());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/password/set")
    public ResponseEntity<AuthResult> setPassword(
            @RequestBody @Valid PasswordRequest request
    ) {
        AuthResult result = authFlowService.setPassword(request.phone(), request.password());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/password/change")
    public ResponseEntity<AuthResult> changePassword(
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        AuthResult result = authFlowService.changePassword(
                request.phone(),
                request.oldPassword(),
                request.newPassword()
        );
        return ResponseEntity.ok(result);
    }
}