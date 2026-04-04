package kg.nurtelecom.web_system_personal_account.transactions.service;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.TransactionsSummary;
import kg.nurtelecom.web_system_personal_account.transactions.util.TransactionsPdfFormatUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionsPdfExportService {

    private static final int DEFAULT_RANGE_DAYS = 90;

    private static final Color TEXT_PRIMARY = ColorConstants.BLACK;
    private static final Color TEXT_SECONDARY = new DeviceRgb(90, 90, 90);
    private static final Color BORDER_COLOR = new DeviceRgb(180, 180, 180);
    private static final Color HEADER_BACKGROUND = new DeviceRgb(245, 245, 245);
    private static final Color ROW_ALT_BACKGROUND = new DeviceRgb(250, 250, 250);
    private static final Color POSITIVE = new DeviceRgb(46, 125, 50);
    private static final Color NEGATIVE = new DeviceRgb(211, 47, 47);

    private final TransactionsService transactionsService;
    private final TransactionsPdfFontProvider fontProvider;

    private TransactionsSummary computeSummary(List<RecentTransactionsDto> transactions) {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (RecentTransactionsDto transaction : transactions) {
            if (transaction.amount().compareTo(BigDecimal.ZERO) >= 0) {
                income = income.add(transaction.amount());
            } else {
                expense = expense.add(transaction.amount().abs());
            }
        }

        return new TransactionsSummary(expense, income, income.subtract(expense));
    }

    private void addHeader(
            Document document,
            LocalDate from,
            LocalDate to,
            PdfFont regularFont,
            PdfFont boldFont
    ) {
        document.add(new Paragraph("WSPA")
                .setFont(boldFont)
                .setFontSize(21)
                .setFontColor(TEXT_PRIMARY)
                .setMarginBottom(4));

        document.add(new Paragraph("Личный кабинет — Финансовая детализация")
                .setFont(regularFont)
                .setFontSize(10)
                .setFontColor(TEXT_SECONDARY)
                .setMarginBottom(18));

        document.add(new Paragraph("Детализация операций")
                .setFont(boldFont)
                .setFontSize(20)
                .setFontColor(TEXT_PRIMARY)
                .setMarginBottom(8));

        document.add(new Paragraph("Период: "
                + TransactionsPdfFormatUtils.formatStartOfDay(from) + " — " + TransactionsPdfFormatUtils.formatEndOfDay(to))
                .setFont(regularFont)
                .setFontSize(10)
                .setFontColor(TEXT_SECONDARY)
                .setMarginBottom(3));

        document.add(new Paragraph("Документ сформирован: "
                + TransactionsPdfFormatUtils.formatDateTime(LocalDateTime.now()))
                .setFont(regularFont)
                .setFontSize(10)
                .setFontColor(TEXT_SECONDARY)
                .setMarginBottom(18));
    }

    private void addFooter(Document document, PdfFont regularFont) {
        document.add(new Paragraph("Данный документ является информационным и сформирован автоматически системой WSPA.")
                .setFont(regularFont)
                .setFontSize(8)
                .setFontColor(TEXT_SECONDARY)
                .setMarginTop(16)
                .setMarginBottom(2));

        document.add(new Paragraph("Дата формирования: "
                + TransactionsPdfFormatUtils.formatDateTime(LocalDateTime.now()))
                .setFont(regularFont)
                .setFontSize(8)
                .setFontColor(TEXT_SECONDARY)
                .setMarginTop(0));
    }
}
