package kg.nurtelecom.web_system_personal_account.profile.provider.stub;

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

    private static final BigDecimal STUB_BALANCE_AMOUNT =
            new BigDecimal("100.00");
    private static final String STUB_CURRENCY = "KGS";


    @Override
    public BalanceDto getBalance(UUID userId) {
        LOGGER.debug(
                "Stub: returning balance for userId={}",
                userId
        );
        return new BalanceDto(
                STUB_BALANCE_AMOUNT,
                STUB_CURRENCY
        );
    }
}
