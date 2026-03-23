package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeDto;

import java.util.UUID;

public interface TariffChangeProvider {
    TariffChangeDto getTariffChange(UUID userId);
}
