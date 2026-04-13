package kg.nurtelecom.web_system_personal_account.transactions.service.provider;

import kg.nurtelecom.web_system_personal_account.auth.service.AuthUserService;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingPageResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingTransactionResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.TransactionsSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor;

@Component
@RequiredArgsConstructor
public class BillingTransactionsProvider implements TransactionsProvider {

    private static final int DAYS_BACK = 365;

    private final BillingHttpClient billingHttpClient;
    private final AuthUserService authUserService;

    @Override
    public PageResponse<RecentTransactionsDto> getTransactions(
            UUID userId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {
        String ban = authUserService.getBanByUserId(userId);

        LocalDateTime effectiveTo = (to != null) ? to.atTime(LocalTime.MAX) : LocalDateTime.now();
        LocalDateTime effectiveFrom = (from != null) ? from.atStartOfDay() : effectiveTo.minusDays(DAYS_BACK);

        BillingPageResponse<BillingTransactionResponse> billingPage =
                billingHttpClient.getTransactions(ban, effectiveFrom, effectiveTo, pageable);

        if (billingPage == null || billingPage.content() == null) {
            return new PageResponse<>(List.of(), 0, true);
        }

        List<RecentTransactionsDto> items = billingPage.content().stream()
                .map(this::toDto)
                .toList();

        return new PageResponse<>(items, billingPage.totalElements(), billingPage.last());
    }

    @Override
    public TransactionsSummary getTransactionTotals(UUID userId, LocalDate from, LocalDate to) {
        String ban = authUserService.getBanByUserId(userId);

        LocalDateTime effectiveTo = (to != null) ? to.atTime(LocalTime.MAX) : LocalDateTime.now();
        LocalDateTime effectiveFrom = (from != null) ? from.atStartOfDay() : effectiveTo.minusDays(DAYS_BACK);

        Pageable unpaged = org.springframework.data.domain.PageRequest.of(0, 100_000);
        var billingPage = billingHttpClient.getTransactions(ban, effectiveFrom, effectiveTo, unpaged);

        if (billingPage == null || billingPage.content() == null) {
            return new TransactionsSummary(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (var tx : billingPage.content()) {
            BigDecimal rawAmount = tx.amount() != null ? tx.amount() : BigDecimal.ZERO;
            BigDecimal amount = kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor(rawAmount);
            if (amount.compareTo(BigDecimal.ZERO) >= 0) {
                income = income.add(amount);
            } else {
                expense = expense.add(amount.abs());
            }
        }

        return new TransactionsSummary(income, expense, income.subtract(expense));
    }

    public RecentTransactionsDto toDto(BillingTransactionResponse transactionResponse) {
        BigDecimal amount = toMajor(transactionResponse.amount());

        String description = (transactionResponse.description() != null && !transactionResponse.description().isBlank())
                ? transactionResponse.description() : transactionResponse.title();

        String status = transactionResponse.type() != null ? transactionResponse.type().toUpperCase() : "UNKNOWN";

        return new RecentTransactionsDto(
                String.valueOf(transactionResponse.id()),
                transactionResponse.createDateTime(),
                description,
                amount,
                status
        );
    }
}
