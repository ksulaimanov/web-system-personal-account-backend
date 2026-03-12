package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.OtpRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.OtpVerifyRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.RegistrationRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.AuthUserPasswordRequest;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.OtpEntry;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthFlowService;
import kg.nurtelecom.web_system_personal_account.auth.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class TestController {

    private final AuthFlowService authFlowService;
    private final OtpService otpService;

    public TestController(AuthFlowService authFlowService,
                              OtpService otpService) {
        this.authFlowService = authFlowService;
        this.otpService = otpService;
    }

    /**
     * Шаг 1 — ввод телефона
     */
    @PostMapping("/start")
    public ResponseEntity<AuthResult> startAuth(
            @RequestBody @Valid OtpRequest request
    ) {
        AuthResult result = authFlowService.startAuth(request.phone());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/register/email")
    public ResponseEntity<AuthResult> registerEmail(
            @RequestBody RegistrationRequest request
    ) {

        AuthResult result = authFlowService.sendOtpToEmail(
                request.phone(),
                request.email()
        );

        return ResponseEntity.ok(result);
    }

    /**
     * Шаг 2 — проверить OTP
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResult> verifyOtp(
            @RequestBody @Valid OtpVerifyRequest request
    ) {

        System.out.println("REQUEST PHONE = " + request.phone());
        System.out.println("REQUEST CHANNEL = " + request.channel());
        System.out.println("REQUEST OTP = " + request.otp());
        AuthResult result = authFlowService.verifyOtp(
                        request.phone(),
                        request.channel(),
                        request.otp(),
                        request.email()
        );

        return ResponseEntity.ok(result);
    }

    /**
     * Шаг 3 — логин по паролю
     */
    @PostMapping("/login-password")
    public ResponseEntity<AuthResult> loginPassword(
            @RequestBody @Valid AuthUserPasswordRequest request
    ) {

        AuthResult result = authFlowService.verifyPassword(
                        request.getPhone(),
                        request.getPassword()
                );

        return ResponseEntity.ok(result);
    }

    /**
     * Генерация OTP вручную (для тестов)
     */
//    @PostMapping("/otp/generate")
//    public ResponseEntity<String> generateOtp(
//            @RequestBody @Valid OtpRequest request
//    ) {
//
//        String otp = otpService.generateOtp(
//                        request.phone(),
//                        request.channel()
//                );
//
//        return ResponseEntity.ok(otp);
//    }
//
//    /**
//     * Получить OTP из Redis (для теста)
//     */
//    @PostMapping("/otp/get")
//    public ResponseEntity<?> getOtp(
//            @RequestBody @Valid OtpRequest request
//    ) {
//
//        Optional<OtpEntry> otp =
//                otpService.getOtp(
//                        request.phone(),
//                        request.channel()
//                );
//
//        return ResponseEntity.ok(otp);
//    }
}