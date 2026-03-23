package kg.nurtelecom.web_system_personal_account.billing.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BillingMoneyUtils {

    private static final BigDecimal DIVISOR = new BigDecimal("100000");
    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private BillingMoneyUtils() {
    }

    public static BigDecimal toMajor(long value) {
        return BigDecimal.valueOf(value)
                .divide(DIVISOR, SCALE, ROUNDING);
    }
}