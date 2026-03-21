package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.TransactionsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@Profile("stub")
public class StubTransactionsProvider
        implements TransactionsProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(StubTransactionsProvider.class);
    private static final String STUB_TRANSACTION_ID = "TX-1";
    private static final String STUB_TRANSACTION_DESCRIPTION = "Stub transaction";
    private static final BigDecimal STUB_TRANSACTION_AMOUNT = new BigDecimal("10.00");
    private static final String STUB_CURRENCY = "KGS";
    private static final String STUB_TRANSACTION_STATUS = "SUCCESS";


    @Override
    public List<RecentTransactionDto> getRecentTransactions(
            UUID userId,
            int limit) {

        LOGGER.debug("Stub: returning transactions"
                        + " for userId={}, limit={}",
                userId,
                limit
        );
        return List.of(
                new RecentTransactionDto(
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
