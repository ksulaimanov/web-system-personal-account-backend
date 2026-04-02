package kg.nurtelecom.web_system_personal_account.settings.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InitEmailChangeRequest(
        @NotBlank
        @Size(min = 8)
        String currentPassword,

        @NotBlank
        @Email
        String newEmail
) {
}