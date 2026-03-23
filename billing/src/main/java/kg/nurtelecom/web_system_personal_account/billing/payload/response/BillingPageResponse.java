package kg.nurtelecom.web_system_personal_account.billing.payload.response;

import java.util.List;

public record BillingPageResponse<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int number,
        int size,
        boolean last
) {}
