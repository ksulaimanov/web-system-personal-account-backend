package kg.nurtelecom.web_system_personal_account.transactions.service;

import java.time.LocalDate;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.transactions.service.provider.TransactionsProvider;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final CurrentUserIdService currentUserIdService;

    private static final int MAX_PAGE_SIZE = 100;

    private final TransactionsProvider transactionsProvider;

    public PageResponse<RecentTransactionDto> getTransactions(LocalDate from, LocalDate to, int page, int size) {
        UUID userId = currentUserIdService.getCurrentUserId();

        return transactionsProvider.getTransactions(userId, from, to, page, Math.min(size, MAX_PAGE_SIZE));
    }
}
