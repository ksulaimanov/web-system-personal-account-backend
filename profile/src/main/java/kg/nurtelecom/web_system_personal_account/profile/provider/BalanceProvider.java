package kg.nurtelecom.web_system_personal_account.profile.provider;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.BalanceDto;

public interface BalanceProvider {
    BalanceDto getBalance(UUID userId);
}
