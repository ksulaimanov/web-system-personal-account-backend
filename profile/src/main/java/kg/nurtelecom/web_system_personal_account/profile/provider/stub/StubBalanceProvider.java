package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

import kg.nurtelecom.web_system_personal_account.profile.config.BillingStubProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.BalanceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Profile("stub")
public class StubBalanceProvider implements BalanceProvider {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(StubBalanceProvider.class);

    private static final String BLOCK_NAME = "balance";

    private final BillingStubProperties stubProperties;

    public StubBalanceProvider(BillingStubProperties stubProperties) {
        this.stubProperties = stubProperties;
    }


    @Override
    public BalanceDto getBalance(UUID userId) {
        if (stubProperties.shouldFail(BLOCK_NAME)) {
            LOGGER.warn("Stub: simulating failure for block={}", BLOCK_NAME);
            throw new RuntimeException(
                    "Stub simulated failure for block: " + BLOCK_NAME
            );
        }

        LOGGER.debug("Stub: returning balance for userId={}", userId);

        BillingStubProperties.BalanceStub data = stubProperties.balance();
        return new BalanceDto(
                data.amount(),
                data.currency()
        );
    }
}
