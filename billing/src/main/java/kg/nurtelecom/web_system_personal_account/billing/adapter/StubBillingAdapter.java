package kg.nurtelecom.web_system_personal_account.billing.adapter;

import org.springframework.stereotype.Component;

@Component
public class StubBillingAdapter implements BillingAdapter {

    @Override
    public String getCurrentPricePlan(String ban) {
        return ban;
    }

    @Override
    public void changePricePlan(String ban, String pricePlanId) {

    }
}