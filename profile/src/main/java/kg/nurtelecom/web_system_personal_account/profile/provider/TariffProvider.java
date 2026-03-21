package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import java.util.UUID;

public interface TariffProvider {

    TariffDto getTariff(UUID userId);
}
