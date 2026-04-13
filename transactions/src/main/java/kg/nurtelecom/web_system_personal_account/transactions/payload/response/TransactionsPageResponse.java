package kg.nurtelecom.web_system_personal_account.transactions.payload.response;

import java.util.List;

public record TransactionsPageResponse(
        List<RecentTransactionsDto> items,
        long totalElements,
        boolean isLastPage,
        TransactionsSummary summary
) {
}

