package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

import kg.nurtelecom.web_system_personal_account.profile.config.BillingStubProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.ServicesProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Profile("stub")
public class StubServicesProvider implements ServicesProvider {

    private static final Logger LOGGER = LoggerFactory.getLogger(StubServicesProvider.class);

    private static final String BLOCK_NAME = "services";

    private final BillingStubProperties stubProperties;

    public StubServicesProvider(BillingStubProperties stubProperties) {
        this.stubProperties = stubProperties;
    }

    @Override
    public List<ActiveServiceDto> getActiveServices(UUID userId, int limit) {
        if (stubProperties.shouldFail(BLOCK_NAME)) {
            LOGGER.warn("Stub: simulating failure for block={}", BLOCK_NAME);
            throw new RuntimeException(
                    "Stub simulated failure for block: " + BLOCK_NAME
            );
        }

        LOGGER.debug("Stub: returning services for userId={}, limit={}", userId, limit);

        return stubProperties.services().stream()
                .limit(limit)
                .map(s -> new ActiveServiceDto(
                        s.id(),
                        s.name(),
                        s.description(),
                        s.price(),
                        s.currency()
                ))
                .toList();
    }
}
