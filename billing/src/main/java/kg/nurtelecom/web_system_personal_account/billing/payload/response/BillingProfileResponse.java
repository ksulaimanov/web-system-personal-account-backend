package kg.nurtelecom.web_system_personal_account.billing.payload.response;

public record BillingProfileResponse(
        Long id,
        String ban,
        String msisdn,
        BillingTariffPlanResponse currentPricePlan,
        String nextRecuringChargeDate
) {}
