package kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard;

import jakarta.validation.constraints.NotBlank;

public record TariffDto(@NotBlank String id, @NotBlank String name, String description) {}
