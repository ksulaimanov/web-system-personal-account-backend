package kg.nurtelecom.web_system_personal_account.transactions.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.TransactionsPageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.TransactionsSummary;
import kg.nurtelecom.web_system_personal_account.transactions.service.provider.TransactionsProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionsService {

    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CurrentUserIdService currentUserIdService;
    private final TransactionsProvider transactionsProvider;


    public TransactionsPageResponse getTransactions(LocalDate from, LocalDate to, Pageable pageable) {

        UUID userId = currentUserIdService.getCurrentUserId();

        PageResponse<RecentTransactionsDto> page = transactionsProvider.getTransactions(userId, from, to, pageable);
        TransactionsSummary summary = transactionsProvider.getTransactionTotals(userId, from, to);

        return new TransactionsPageResponse(page.items(), page.totalElements(), page.isLastPage(), summary);
    }

    public LocalDate parseToLocalDate(String datetime) {
        try {
            return LocalDateTime.parse(datetime, DATETIME_FORMAT).toLocalDate();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format: '" + datetime + "'. Expected: yyyy-MM-dd HH:mm:ss", e);
        }
    }
}