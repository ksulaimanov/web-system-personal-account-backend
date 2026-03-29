package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;

public record TariffChangeDto(
        @NotNull
        TariffChangeStatus status,

        @NotBlank
        String requestedTariffId,

        @NotNull
        Instant startedAt,

        String lastError
) {}
