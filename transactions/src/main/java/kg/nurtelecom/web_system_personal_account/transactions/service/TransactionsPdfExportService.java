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
}
