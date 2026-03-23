package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import kg.nurtelecom.web_system_personal_account.auth.service.AuthUserService;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingPageResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingTransactionResponse;
import kg.nurtelecom.web_system_personal_account.profile.enums.ProfileCurrency;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.TransactionsProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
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
    public List<RecentTransactionDto> getRecentTransactions(UUID userId, int limit) {
        String ban = authUserService.getBanByUserId(userId);

        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusDays(DAYS_BACK);

        BillingPageResponse<BillingTransactionResponse> page =
                billingHttpClient.getTransactions(ban, from, to, 0, limit);

        if (page == null || page.content() == null) {
            return List.of();
        }

        return page.content().stream().map(this::toDto).toList();
    }

    @Override
    public PageResponse<RecentTransactionDto> getTransactions(
            UUID userId,
            LocalDate from,
            LocalDate to,
            int page,
            int size
    ) {

        String ban = authUserService.getBanByUserId(userId);

        LocalDateTime effectiveTo = (to != null) ? to.atTime(LocalTime.MAX) : LocalDateTime.now();
        LocalDateTime effectiveFrom = (from != null) ? from.atStartOfDay() : effectiveTo.minusDays(DAYS_BACK);

        BillingPageResponse<BillingTransactionResponse> billingPage =
                billingHttpClient.getTransactions(ban, effectiveFrom, effectiveTo, page, size);

        if (billingPage == null || billingPage.content() == null) {
            return new PageResponse<>(List.of(), 0, 0, page, size, true);
        }

        List<RecentTransactionDto> items = billingPage.content().stream()
                .map(this::toDto)
                .toList();

        return new PageResponse<>(
                items,
                billingPage.totalElements(),
                billingPage.totalPages(),
                billingPage.number(),
                billingPage.size(),
                billingPage.last()
        );
    }

    public RecentTransactionDto toDto(BillingTransactionResponse transactionResponse) {
        BigDecimal amount = toMajor(Math.abs(transactionResponse.amount()));

        String description = (
                transactionResponse.description() != null && !transactionResponse.description().isBlank())
                ? transactionResponse.description() : transactionResponse.title();

        String status = transactionResponse.type() != null ? transactionResponse.type().toUpperCase() : "UNKNOWN";

        return new RecentTransactionDto(
                String.valueOf(transactionResponse.id()),
                transactionResponse.createDateTime().toInstant(ZoneOffset.UTC),
                description,
                amount,
                ProfileCurrency.KGS,
                status
        );
    }
}
