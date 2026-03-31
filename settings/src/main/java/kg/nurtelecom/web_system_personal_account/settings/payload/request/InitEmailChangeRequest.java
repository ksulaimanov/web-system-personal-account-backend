package kg.nurtelecom.web_system_personal_account.settings.payload.request;

import java.util.UUID;

public record InitEmailChangeRequest(
        UUID userId,
        String currentPassword,
        String newEmail
) {
}