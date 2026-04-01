package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeEmailConfirmRequest(

        @NotBlank
        @Email
        String newEmail,

        @NotBlank
        @Size(min = 6, max = 6)
        String otp

) {
}
