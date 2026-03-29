package kg.nurtelecom.web_system_personal_account.profile.provider;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;

public interface TransactionsProvider {

    List<RecentTransactionDto> getRecentTransactions(UUID userId, int limit);

    PageResponse<RecentTransactionDto> getTransactions(UUID userId, LocalDate from, LocalDate to, int page, int size);
}
