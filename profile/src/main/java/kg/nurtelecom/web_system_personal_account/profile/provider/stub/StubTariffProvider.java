package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

import kg.nurtelecom.web_system_personal_account.profile.config.BillingStubProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.TariffProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Profile("stub")
public class StubTariffProvider implements TariffProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(StubTariffProvider.class);

    private static final String BLOCK_NAME = "tariff";

    private final BillingStubProperties stubProperties;

    public StubTariffProvider(BillingStubProperties stubProperties) {
        this.stubProperties = stubProperties;
    }


    @Override
    public TariffDto getTariff(UUID userId) {
        if (stubProperties.shouldFail(BLOCK_NAME)) {
            LOGGER.warn("Stub: simulating failure for block={}", BLOCK_NAME);
            throw new RuntimeException(
                    "Stub simulated failure for block: " + BLOCK_NAME
            );
        }

        LOGGER.debug("Stub: returning tariff for userId={}", userId);

        BillingStubProperties.TariffStub data = stubProperties.tariff();
        return new TariffDto(
                data.id(),
                data.name(),
                data.description()
        );
    }
}
