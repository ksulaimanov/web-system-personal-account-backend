package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.profile.payload.request.ProfileTransactionRequest;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.profile.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<PageResponse<RecentTransactionDto>> getTransactions(
            @RequestBody @Valid ProfileTransactionRequest filter,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        UUID userId = resolveAuthenticatedUserId();

        LocalDate from = transactionService.parseToLocalDate(filter.startDate());
        LocalDate to = transactionService.parseToLocalDate(filter.endDate());

        PageResponse<RecentTransactionDto> transactions = transactionService.getTransactions(userId, from, to, pageable);

        return ResponseEntity.ok(transactions);
    }

    private UUID resolveAuthenticatedUserId() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof UUID userId) {
            return userId;
        }

        throw new IllegalArgumentException("Invalid principal type");
    }
}
