package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import kg.nurtelecom.web_system_personal_account.billing.adapter.BillingAdapter;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BillingAdapterDefault implements BillingAdapter {

    private final BillingHttpClient billingHttpClient;

    @Override
    public String getCurrentTariffPlan(String ban, String language) {
        BillingProfileResponse profile = billingHttpClient.getProfile(ban, language);

        if (profile == null || profile.currentPricePlan() == null) {
            return null;
        }

        return String.valueOf(profile.currentPricePlan().id());
    }

    @Override
    public void changeTariffPlan(String ban, String pricePlanId) {
        billingHttpClient.changePricePlan(ban, pricePlanId);
    }
}
