package kg.nurtelecom.web_system_personal_account.billing.payload.request;

public record TransactionFilterRequest(
        String startDate,
        String endDate
) {
}
