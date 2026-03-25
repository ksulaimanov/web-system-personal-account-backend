package kg.nurtelecom.web_system_personal_account.billing.payload.response;

public record BillingServiceAvailableResponse(
        Long id,
        String title,
        String subTitle,
        Long cost,
        Long categoryId
) {
}
