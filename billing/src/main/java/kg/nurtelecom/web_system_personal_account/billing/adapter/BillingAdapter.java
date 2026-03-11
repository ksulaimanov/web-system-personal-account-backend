package kg.nurtelecom.web_system_personal_account.billing.adapter;

public interface BillingAdapter {
    String getCurrentPricePlan(String ban);
    void changePricePlan(String ban, String pricePlanId);
}
