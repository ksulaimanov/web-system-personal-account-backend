package kg.nurtelecom.web_system_personal_account.profile.service;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.profile.provider.TariffProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TariffService {

    private final TariffProvider tariffProvider;

    public TariffDto getCurrentTariff(UUID userId) {
        return tariffProvider.getTariff(userId);
    }

    public List<TariffPlanResponse> getAvailableTariffPlans(UUID userId) {
        return tariffProvider.getAvailableTariffPlans(userId);
    }
}
