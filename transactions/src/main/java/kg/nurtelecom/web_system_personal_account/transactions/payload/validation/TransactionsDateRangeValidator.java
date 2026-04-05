package kg.nurtelecom.web_system_personal_account.transactions.payload.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import kg.nurtelecom.web_system_personal_account.transactions.payload.request.ProfileTransactionsRequest;

public class TransactionsDateRangeValidator
        implements ConstraintValidator<ValidTransactionsDateRange, ProfileTransactionsRequest> {

    private static final DateTimeFormatter DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public boolean isValid(ProfileTransactionsRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }

        LocalDateTime startDate = parseDate(request.startDate());
        LocalDateTime endDate = parseDate(request.endDate());

        if (startDate == null || endDate == null) {
            return true;
        }

        if (!endDate.isBefore(startDate)) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("endDate")
                .addConstraintViolation();
        return false;
    }

    private LocalDateTime parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, DATETIME_FORMAT);
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
