package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;
import java.util.List;
import java.util.UUID;

public interface TransactionsProvider {

    List<RecentTransactionDto> getRecentTransactions(UUID userId, int limit);
}
