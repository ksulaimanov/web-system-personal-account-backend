package kg.nurtelecom.web_system_personal_account.transactions.util;

import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@UtilityClass
public class TransactionsPdfFormatUtils {

    private final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String formatStartOfDay(LocalDate date) {
        return date.atStartOfDay().format(DATE_TIME_FORMAT);
    }

    public String formatEndOfDay(LocalDate date) {
        return date.atTime(LocalTime.of(23, 59, 59)).format(DATE_TIME_FORMAT);
    }

    public String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMAT);
    }

    public String safeDescription(String description) {
        return description == null || description.isBlank() ? "-" : description;
    }

    public String formatSummaryExpense(BigDecimal amount) {
        return "-" + formatAmount(amount.abs()) + " KGS";
    }

    public String formatSummaryIncome(BigDecimal amount) {
        return "+" + formatAmount(amount.abs()) + " KGS";
    }

    public String formatSummaryTotal(BigDecimal amount) {
        String prefix = amount.compareTo(BigDecimal.ZERO) < 0 ? "-" : "";

        return prefix + formatAmount(amount.abs()) + " KGS";
    }

    public String formatRowAmount(BigDecimal amount) {
        String prefix = amount.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "-";

        return prefix + formatAmount(amount.abs());
    }

    private String formatAmount(BigDecimal amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();

        symbols.setDecimalSeparator('.');
        symbols.setGroupingSeparator(' ');

        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);

        return format.format(amount);
    }
}
