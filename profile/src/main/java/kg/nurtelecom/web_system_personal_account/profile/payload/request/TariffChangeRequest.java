package kg.nurtelecom.web_system_personal_account.profile.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TariffChangeRequest(

        @NotBlank
        @Pattern(regexp = "^[1-9]\\d*$", message = "tariffId must be numeric")
        String tariffId
) {}