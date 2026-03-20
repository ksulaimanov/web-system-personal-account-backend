package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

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


    @Override
    public List<ActiveServiceDto> getActiveServices(UUID userId, int limit) {

        LOGGER.debug("Stub: returning empty services"
                        + " for userId={}, limit={}",
                userId,
                limit
        );
        return List.of();
    }
}
