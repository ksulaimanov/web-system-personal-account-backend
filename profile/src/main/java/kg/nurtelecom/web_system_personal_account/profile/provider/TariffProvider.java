package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;

import java.util.List;
import java.util.UUID;

public interface TariffProvider {

    TariffDto getTariff(UUID userId);

    List<TariffPlanResponse> getAvailableTariffPlans(UUID userId);
}
