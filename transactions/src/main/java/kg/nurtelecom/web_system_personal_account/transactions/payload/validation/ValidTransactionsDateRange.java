package kg.nurtelecom.web_system_personal_account.transactions.payload.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TransactionsDateRangeValidator.class)
public @interface ValidTransactionsDateRange {

    String message() default "endDate must be greater than or equal to startDate";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
