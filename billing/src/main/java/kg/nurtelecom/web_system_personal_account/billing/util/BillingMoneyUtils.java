package kg.nurtelecom.web_system_personal_account.billing.util;

import lombok.experimental.UtilityClass;

import java.math.BigDecimal;
import java.math.RoundingMode;

@UtilityClass
public class BillingMoneyUtils {

    BigDecimal DIVISOR = BigDecimal.valueOf(100_000);
    int SCALE = 2;
    RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public BigDecimal toMajor(long value) {
        return BigDecimal.valueOf(value)
                .divide(DIVISOR, SCALE, ROUNDING);
    }
}