package kg.nurtelecom.web_system_personal_account.transactions.service.provider;

import kg.nurtelecom.web_system_personal_account.transactions.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionDto;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.UUID;

public interface TransactionsProvider {
    PageResponse<RecentTransactionDto> getTransactions(UUID userId, LocalDate from, LocalDate to, Pageable pageable);
}
