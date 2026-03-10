package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OtpVerifyRequest(

        @NotBlank
        @Pattern(regexp = "^\\+[1-9]\\d{12}$", message = "Phone must be like +996XXXXXXXXX")
        String phone,

        @NotBlank
        String channel,

        @NotBlank
        @Size(min = 4, max = 8)
        String otp,

        @Email
        String email

) {
}