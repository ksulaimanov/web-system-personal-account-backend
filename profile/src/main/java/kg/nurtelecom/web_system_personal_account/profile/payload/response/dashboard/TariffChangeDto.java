package kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;

import java.time.Instant;

public record TariffChangeDto(
        @NotNull
        TariffChangeStatus status,

        @NotBlank
        String requestedTariffId,

        @NotNull
        Instant startedAt,

        String lastError
) {}
