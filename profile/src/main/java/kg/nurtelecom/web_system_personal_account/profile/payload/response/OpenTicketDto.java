package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record OpenTicketDto(
        @NotBlank
        UUID id,

        @NotBlank
        String subject,

        @NotBlank
        String status,

        @NotNull
        Instant createdAt
) {}