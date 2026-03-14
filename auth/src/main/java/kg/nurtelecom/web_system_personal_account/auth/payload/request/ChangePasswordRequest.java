package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(

        @NotBlank
        @Pattern(regexp = "^\\+[1-9]\\d{12}$", message = "Phone must be like +996XXXXXXXXX")
        String phone,

        @NotBlank
        @Size(min = 8)
        String oldPassword,

        @NotBlank
        @Size(min = 8)
        String newPassword

) {}
