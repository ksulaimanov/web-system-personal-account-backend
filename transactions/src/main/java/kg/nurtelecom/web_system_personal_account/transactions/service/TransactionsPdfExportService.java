package kg.nurtelecom.web_system_personal_account.transactions.service;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.TransactionsSummary;
import kg.nurtelecom.web_system_personal_account.transactions.util.TransactionsPdfFormatUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    public void exportToPdf(LocalDate from, LocalDate to, Pageable pageable, OutputStream out) {
        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        LocalDate effectiveFrom = from != null ? from : effectiveTo.minusDays(DEFAULT_RANGE_DAYS);

        if (effectiveFrom.isAfter(effectiveTo)) {
            throw new IllegalArgumentException("from must be less than or equal to to");
        }

        List<RecentTransactionsDto> transactions = transactionsService
                .getTransactions(effectiveFrom, effectiveTo, pageable)
                .items();

        TransactionsSummary summary = computeSummary(transactions);

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument, PageSize.A4);
            document.setMargins(28, 28, 28, 28);

            PdfFont regularFont = fontProvider.createRegularFont();
            PdfFont boldFont = fontProvider.createBoldFontOrFallback(regularFont);

            addHeader(document, effectiveFrom, effectiveTo, regularFont, boldFont);
            addSummary(document, summary, regularFont, boldFont);
            addTransactionsTable(document, transactions, regularFont, boldFont);
            addFooter(document, regularFont);

            document.close();
        } catch (IOException ex) {
            log.error("PDF generation failed", ex);
            throw new IllegalStateException("Could not generate transactions PDF", ex);
        }
    }

    public String buildFilename(LocalDate from, LocalDate to) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        return "transactions_" + from.format(fmt) + "_" + to.format(fmt) + ".pdf";
    }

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

    private void addSummary(Document document, TransactionsSummary summary, PdfFont regularFont, PdfFont boldFont) {
        Table cards = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1}))
                .useAllAvailableWidth()
                .setFontSize(16)
                .setMarginBottom(20);

        cards.addCell(createSummaryCell(
                "Расходы",
                "Всего списаний",
                TransactionsPdfFormatUtils.formatSummaryExpense(summary.totalExpense()),
                NEGATIVE,
                regularFont,
                boldFont
        ));
        cards.addCell(createSummaryCell(
                "Пополнения",
                "Всего зачислений",
                TransactionsPdfFormatUtils.formatSummaryIncome(summary.totalIncome()),
                POSITIVE,
                regularFont,
                boldFont
        ));
        cards.addCell(createSummaryCell(
                "Итого",
                "Итоговый баланс",
                TransactionsPdfFormatUtils.formatSummaryTotal(summary.netBalance()),
                summary.netBalance().compareTo(BigDecimal.ZERO) < 0 ? NEGATIVE : POSITIVE,
                regularFont,
                boldFont
        ));

        document.add(cards);
    }

    private Cell createSummaryCell(
            String title,
            String subtitle,
            String amount,
            Color amountColor,
            PdfFont regularFont,
            PdfFont boldFont
    ) {
        Cell cell = new Cell()
                .setBorder(new SolidBorder(BORDER_COLOR, 1))
                .setPadding(12)
                .setBackgroundColor(ColorConstants.WHITE);

        cell.add(new Paragraph(title)
                .setFont(boldFont)
                .setFontSize(11)
                .setFontColor(TEXT_PRIMARY)
                .setMarginBottom(5));

        cell.add(new Paragraph(subtitle)
                .setFont(regularFont)
                .setFontSize(9)
                .setFontColor(TEXT_SECONDARY)
                .setMarginBottom(8));

        cell.add(new Paragraph()
                .add(new Text(amount)
                .setFont(boldFont)
                .setFontSize(16)
                .setFontColor(amountColor))
                .setMarginBottom(0));

        return cell;
    }

    private void addTransactionsTable(
            Document document,
            List<RecentTransactionsDto> transactions,
            PdfFont regularFont,
            PdfFont boldFont
    ) {
        document.add(new Paragraph("Список операций (" + transactions.size() + ")")
                .setFont(boldFont)
                .setFontSize(13)
                .setFontColor(TEXT_PRIMARY)
                .setMarginBottom(8));

        Table table = new Table(UnitValue.createPercentArray(new float[]{25, 55, 20}))
                .useAllAvailableWidth()
                .setBorder(new SolidBorder(BORDER_COLOR, 1));

        table.addHeaderCell(createHeaderCell("Дата и время", boldFont));
        table.addHeaderCell(createHeaderCell("Описание", boldFont));
        table.addHeaderCell(createHeaderCell("Сумма", boldFont).setTextAlignment(TextAlignment.RIGHT));

        if (transactions.isEmpty()) {
            Cell emptyCell = new Cell(1, 3)
                    .setBorder(new SolidBorder(BORDER_COLOR, 1))
                    .setPadding(22)
                    .setTextAlignment(TextAlignment.CENTER);

            emptyCell.add(new Paragraph("За выбранный период операций не найдено")
                    .setFont(regularFont)
                    .setFontSize(9)
                    .setFontColor(TEXT_PRIMARY)
                    .setMargin(0));

            table.addCell(emptyCell);
            document.add(table);
            return;
        }

        boolean alternate = false;
        for (RecentTransactionsDto transaction : transactions) {
            Color rowBackground = alternate ? ROW_ALT_BACKGROUND : ColorConstants.WHITE;

            table.addCell(createBodyCell(
                    TransactionsPdfFormatUtils.formatDateTime(transaction.date()),
                    regularFont,
                    rowBackground,
                    TEXT_PRIMARY,
                    TextAlignment.LEFT
            ));
            table.addCell(createBodyCell(
                    TransactionsPdfFormatUtils.safeDescription(transaction.description()),
                    regularFont,
                    rowBackground,
                    TEXT_PRIMARY,
                    TextAlignment.LEFT
            ));
            table.addCell(createBodyCell(
                    TransactionsPdfFormatUtils.formatRowAmount(transaction.amount()),
                    boldFont,
                    rowBackground,
                    transaction.amount().compareTo(BigDecimal.ZERO) < 0 ? NEGATIVE : POSITIVE,
                    TextAlignment.RIGHT
            ));

            alternate = !alternate;
        }

        document.add(table);
    }

    private Cell createHeaderCell(String value, PdfFont boldFont) {
        Cell cell = new Cell()
                .setBackgroundColor(HEADER_BACKGROUND)
                .setBorder(new SolidBorder(BORDER_COLOR, 1))
                .setPadding(9);

        cell.add(new Paragraph(value)
                .setFont(boldFont)
                .setFontSize(9)
                .setFontColor(TEXT_PRIMARY)
                .setMargin(0));

        return cell;
    }

    private Cell createBodyCell(
            String value,
            PdfFont font,
            Color backgroundColor,
            Color textColor,
            TextAlignment textAlignment
    ) {
        Cell cell = new Cell()
                .setBackgroundColor(backgroundColor)
                .setBorder(new SolidBorder(BORDER_COLOR, 1))
                .setPadding(9)
                .setTextAlignment(textAlignment);

        cell.add(new Paragraph(value)
                .setFont(font)
                .setFontSize(9)
                .setFontColor(textColor)
                .setMargin(0));

        return cell;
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
