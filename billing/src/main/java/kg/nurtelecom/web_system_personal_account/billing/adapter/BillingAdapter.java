package kg.nurtelecom.web_system_personal_account.billing.adapter;

public interface BillingAdapter {
    String getCurrentTariffPlan(String ban, String language);
    
    void changeTariffPlan(String ban, String pricePlanId);
}
