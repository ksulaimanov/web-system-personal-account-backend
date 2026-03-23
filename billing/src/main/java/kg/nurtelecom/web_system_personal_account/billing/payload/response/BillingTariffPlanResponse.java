package kg.nurtelecom.web_system_personal_account.billing.payload.response;

public record BillingTariffPlanResponse(
        Long id,
        String title,
        String subTitle,
        Long cost
) {
}
