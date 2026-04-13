package kg.nurtelecom.web_system_personal_account.transactions.controller.api;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.transactions.payload.request.ProfileTransactionsRequest;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.PageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.TransactionsPageResponse;
import kg.nurtelecom.web_system_personal_account.transactions.service.TransactionsPdfExportService;
import kg.nurtelecom.web_system_personal_account.transactions.service.TransactionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionsController {

    private final TransactionsService transactionsService;
    private final TransactionsPdfExportService transactionsPdfExportService;

    @PostMapping
    public ResponseEntity<TransactionsPageResponse> getTransactions(
            @RequestBody @Valid ProfileTransactionsRequest filter,
            @PageableDefault(size = 20) Pageable pageable
    ) {

        LocalDate from = transactionsService.parseToLocalDate(filter.startDate());
        LocalDate to = transactionsService.parseToLocalDate(filter.endDate());

        TransactionsPageResponse transactions = transactionsService.getTransactions(from, to, pageable);

        return ResponseEntity.ok(transactions);
    }

    @PostMapping(value = "/export")
    public void exportTransactionsPdf(
            @RequestBody @Valid ProfileTransactionsRequest filter,
            @PageableDefault(size = 20) Pageable pageable,
            HttpServletResponse response
    ) throws IOException {

        LocalDate from = transactionsService.parseToLocalDate(filter.startDate());
        LocalDate to = transactionsService.parseToLocalDate(filter.endDate());

        String filename = transactionsPdfExportService.buildFilename(from, to);

        transactionsPdfExportService.exportToPdf(from, to, pageable, response.getOutputStream());

        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"");
        response.getOutputStream().flush();
    }
}
