package kg.nurtelecom.web_system_personal_account.profile.service;

import java.time.LocalDate;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.TransactionsProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private static final int MAX_PAGE_SIZE = 100;

    private final TransactionsProvider transactionsProvider;

    public PageResponse<RecentTransactionDto> getTransactions(
            UUID userId, LocalDate from, LocalDate to, int page, int size) {
        return transactionsProvider.getTransactions(userId, from, to, page, Math.min(size, MAX_PAGE_SIZE));
    }
}
