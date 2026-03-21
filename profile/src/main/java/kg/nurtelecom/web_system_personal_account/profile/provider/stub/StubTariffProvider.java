package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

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

    private static final String STUB_TARIFF_ID = "TARIF-1";
    private static final String STUB_TARIFF_NAME = "Basic tariff";
    private static final String STUB_TARIFF_DESCRIPTION = "Stub tariff for local development";


    @Override
    public TariffDto getTariff(UUID userId) {
        LOGGER.debug("Stub: returning tariff for userId={}", userId);
        return new TariffDto(
                STUB_TARIFF_ID,
                STUB_TARIFF_NAME,
                STUB_TARIFF_DESCRIPTION
        );
    }
}
