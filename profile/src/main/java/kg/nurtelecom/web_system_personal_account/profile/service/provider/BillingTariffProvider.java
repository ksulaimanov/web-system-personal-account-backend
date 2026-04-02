package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthUserService;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingProfileResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingTariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.profile.provider.TariffProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import static kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor;

@Component
@RequiredArgsConstructor
public class BillingTariffProvider implements TariffProvider {

    private final BillingHttpClient billingHttpClient;
    private final AuthUserService authUserService;

    @Override
    public TariffDto getTariff(UUID userId, String language) {
        String ban = authUserService.getBanByUserId(userId);

        BillingProfileResponse profile = billingHttpClient.getProfile(ban, language);

        if (profile == null || profile.currentPricePlan() == null) {
            return null;
        }

        return mapToTariffDto(profile);
    }

    @Override
    public List<TariffPlanResponse> getAvailableTariffPlans(UUID userId, String language) {
        String ban = authUserService.getBanByUserId(userId);
        List<BillingTariffPlanResponse> plans = billingHttpClient.getAvailableTariffPlans(ban, language);

        if (plans == null) {
            return List.of();
        }

        return plans.stream()
                .map(plan -> new TariffPlanResponse(
                        plan.id(),
                        plan.title(),
                        plan.subTitle(),
                        toMajor(plan.cost())))
                .toList();
    }

    private TariffDto mapToTariffDto(BillingProfileResponse profile) {
        BillingTariffPlanResponse plan = profile.currentPricePlan();

        BigDecimal cost = toMajor(Math.abs(plan.cost()));

        return new TariffDto(
                String.valueOf(plan.id()),
                plan.title(),
                plan.subTitle(),
                cost,
                profile.nextRecuringChargeDate()
        );
    }
}
