package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

import kg.nurtelecom.web_system_personal_account.profile.config.BillingStubProperties;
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
    private static final String BLOCK_NAME = "transactions";

    private final BillingStubProperties stubProperties;

    public StubTransactionsProvider(BillingStubProperties stubProperties) {
        this.stubProperties = stubProperties;
    }

    @Override
    public List<RecentTransactionDto> getRecentTransactions(UUID userId, int limit) {
        if (stubProperties.shouldFail(BLOCK_NAME)) {
            LOGGER.warn("Stub: simulating failure for block={}", BLOCK_NAME);
            throw new RuntimeException(
                    "Stub simulated failure for block: " + BLOCK_NAME
            );
        }

        LOGGER.debug("Stub: returning transactions for userId={}, limit={}", userId, limit);

        return stubProperties.transactions().stream()
                .limit(limit)
                .map(t -> new RecentTransactionDto(
                        t.id(),
                        Instant.now(),
                        t.description(),
                        t.amount(),
                        t.currency(),
                        t.status()
                ))
                .toList();
    }
}
