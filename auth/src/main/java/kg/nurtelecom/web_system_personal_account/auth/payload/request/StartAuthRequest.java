package kg.nurtelecom.web_system_personal_account.auth.payload.request;

import jakarta.validation.constraints.NotBlank;

public record StartAuthRequest(

        @NotBlank
        String phone

) {}
