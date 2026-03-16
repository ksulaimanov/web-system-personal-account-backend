package kg.nurtelecom.web_system_personal_account.auth.payload.response;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthReason;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OtpValidationResult {

    private boolean success;
    private AuthReason reason;
    private long retryAfter;

    public static OtpValidationResult success() {
        return new OtpValidationResult(true, null, 0);
    }

    public static OtpValidationResult invalid() {
        return new OtpValidationResult(false, AuthReason.INVALID_OTP, 0);
    }

    public static OtpValidationResult expired() {
        return new OtpValidationResult(false, AuthReason.OTP_EXPIRED, 0);
    }

    public static OtpValidationResult blocked(long retryAfter) {
        return new OtpValidationResult(false, AuthReason.TOO_MANY_ATTEMPTS, retryAfter);
    }
}