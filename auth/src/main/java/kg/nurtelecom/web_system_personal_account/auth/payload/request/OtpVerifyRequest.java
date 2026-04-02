package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;

public record OtpVerifyRequest(

        @NotBlank
        String phone,

        @NotNull
        AuthChannel channel,

        @NotBlank
        @Size(min = 6, max = 6)
        String otp,

        @Email
        String email

) {
}