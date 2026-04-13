package kg.nurtelecom.web_system_personal_account.transactions.payload.response;

import java.math.BigDecimal;

public record TransactionsSummary(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance
) {
}
