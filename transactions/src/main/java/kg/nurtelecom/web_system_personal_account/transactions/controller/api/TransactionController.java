package kg.nurtelecom.web_system_personal_account.transactions.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.transactions.payload.request.ProfileTransactionRequest;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.transactions.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<PageResponse<RecentTransactionDto>> getTransactions(
            @RequestBody @Valid ProfileTransactionRequest filter,
            @PageableDefault(size = 20) Pageable pageable
    ) {

        LocalDate from = transactionService.parseToLocalDate(filter.startDate());
        LocalDate to = transactionService.parseToLocalDate(filter.endDate());

        PageResponse<RecentTransactionDto> transactions = transactionService.getTransactions(from, to, pageable);

        return ResponseEntity.ok(transactions);
    }
}
