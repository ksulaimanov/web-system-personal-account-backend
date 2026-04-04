package kg.nurtelecom.web_system_personal_account.transactions.payload.response;

import java.math.BigDecimal;

public record TransactionsSummary(
        BigDecimal totalExpense,
        BigDecimal totalIncome,
        BigDecimal netBalance
) {
}
