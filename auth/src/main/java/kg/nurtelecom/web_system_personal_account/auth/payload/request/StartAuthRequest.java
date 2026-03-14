package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StartAuthRequest(

        @NotBlank
        String phone

) {}
