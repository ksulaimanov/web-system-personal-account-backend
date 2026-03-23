package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.BalanceDto;

import java.util.UUID;

public interface BalanceProvider {

    BalanceDto getBalance(UUID userId);
}
