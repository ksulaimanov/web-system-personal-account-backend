package kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record OpenTicketDto(
        @NotBlank
        String id,

        @NotBlank
        String subject,

        @NotBlank
        String status,

        @NotNull
        Instant createdAt
) {}