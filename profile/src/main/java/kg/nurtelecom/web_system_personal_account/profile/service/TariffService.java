package kg.nurtelecom.web_system_personal_account.profile.service;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.provider.TariffProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffProvider tariffProvider;

    public TariffDto getCurrentTariff(UUID userId, String language) {
        return tariffProvider.getTariff(userId, language);
    }

    public List<TariffPlanResponse> getAvailableTariffPlans(UUID userId, String language) {
        return tariffProvider.getAvailableTariffPlans(userId, language);
    }
}
