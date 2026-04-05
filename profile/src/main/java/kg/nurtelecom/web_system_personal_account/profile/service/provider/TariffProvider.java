package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;

public interface TariffProvider {
    TariffDto getTariff(UUID userId, String language);
    
    List<TariffPlanResponse> getAvailableTariffPlans(UUID userId, String language);
}
