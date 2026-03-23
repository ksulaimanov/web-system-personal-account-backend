package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingBalanceResponse;
import kg.nurtelecom.web_system_personal_account.profile.enums.ProfileCurrency;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.BalanceProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

import static kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor;

@Component
@RequiredArgsConstructor
public class BillingBalanceProvider implements BalanceProvider {

    private final BillingHttpClient billingHttpClient;
    private final AuthUserRepository authUserRepository;

    @Override
    public BalanceDto getBalance(UUID userId) {
        String ban = resolveBan(userId);

        BillingBalanceResponse response = billingHttpClient.getBalance(ban);

        BigDecimal amount = toMajor(Math.abs(response.balanceValue()));

        return new BalanceDto(amount, ProfileCurrency.KGS);
    }

    private String resolveBan(UUID userId) {
        return authUserRepository.findById(userId)
                .map(AuthUserEntity::getBillingAccountId)
                .filter(ban -> ban != null && !ban.isBlank())
                .orElseThrow(() -> new IllegalStateException("BAN not found for userId=" + userId));
    }
}
