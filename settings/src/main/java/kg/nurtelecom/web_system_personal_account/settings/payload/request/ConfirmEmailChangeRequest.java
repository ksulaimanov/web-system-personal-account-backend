package kg.nurtelecom.web_system_personal_account.settings.payload.request;

import java.util.UUID;

public record ConfirmEmailChangeRequest(
        UUID userId,
        String newEmail,
        String otp
) {
}