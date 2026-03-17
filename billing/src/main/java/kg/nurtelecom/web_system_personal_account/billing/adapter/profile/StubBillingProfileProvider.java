package kg.nurtelecom.web_system_personal_account.billing.adapter.profile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class StubBillingProfileProvider implements BillingProfileProvider {

    private static final String STUB_CURRENCY = "KGS";
    private static final BigDecimal STUB_BALANCE_AMOUNT = new BigDecimal("100.00");
    private static final String STUB_TARIFF_ID = "TARIF-1";
    private static final String STUB_TARIFF_NAME = "Basic tariff";
    private static final String STUB_TARIFF_DESCRIPTION = "Stub tariff";
    private static final String STUB_TRANSACTION_ID = "TX-1";
    private static final String STUB_TRANSACTION_DESCRIPTION = "Stub transaction";
    private static final BigDecimal STUB_TRANSACTION_AMOUNT = new BigDecimal("10.00");
    private static final String STUB_TRANSACTION_STATUS = "SUCCESS";

    @Override
    public BillingBalance getBalance(String billingAccountId) {
        return new BillingBalance(STUB_BALANCE_AMOUNT, STUB_CURRENCY);
    }

    @Override
    public BillingTariff getTariff(String billingAccountId) {
        return new BillingTariff(STUB_TARIFF_ID, STUB_TARIFF_NAME, STUB_TARIFF_DESCRIPTION);
    }

    @Override
    public List<BillingActiveService> getActiveServices(String billingAccountId, int limit) {
        return List.of();
    }

    @Override
    public List<BillingTransaction> getRecentTransactions(String billingAccountId, int limit) {
        return List.of(
                new BillingTransaction(
                        STUB_TRANSACTION_ID,
                        Instant.now(),
                        STUB_TRANSACTION_DESCRIPTION,
                        STUB_TRANSACTION_AMOUNT,
                        STUB_CURRENCY,
                        STUB_TRANSACTION_STATUS
                )
        );
    }
}