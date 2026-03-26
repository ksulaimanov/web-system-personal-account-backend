package kg.nurtelecom.web_system_personal_account.billing.payload.response;

public record BillingServiceCategoryResponse(
        Long id,
        String title,
        Long displayOrder
) {
}
