package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordRequest(

        @NotBlank
        String phone,

        @NotBlank
        @Size(min = 8)
        String password

) {
}
