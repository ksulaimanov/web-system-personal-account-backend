package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeDto;

public interface TariffChangeProvider {
    TariffChangeDto getTariffChange(UUID userId);
}
