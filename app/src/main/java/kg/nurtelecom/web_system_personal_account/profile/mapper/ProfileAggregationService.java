package kg.nurtelecom.web_system_personal_account.profile.mapper;


import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingBalance;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingProfileProvider;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingTariff;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.service.ProfileService;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.TariffDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileAggregationService implements ProfileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileAggregationService.class);

    private final AuthUserRepository authUserRepository;
    private final BillingProfileProvider billingProfileProvider;
    private final ProfileLimitsProperties profileLimitsProperties;

    @Override
    public ProfileResponse getProfile(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId must not be null");
        }
        String billingAccountId = resolveBillingAccountId(userId);
        BalanceDto balance = getBalanceBlock(billingAccountId);
        TariffDto tariff = getTariffBlock(billingAccountId);
        return new ProfileResponse(
                balance,
                tariff,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                null
        );
    }

    private String resolveBillingAccountId(UUID userId) {
        return authUserRepository.findById(userId)
                .map(authUser -> authUser.getBillingAccountId())
                .orElse(null);
    }

    private BalanceDto getBalanceBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return null;
        }
        try {
            BillingBalance balanceFromBilling = billingProfileProvider.getBalance(billingAccountId);
            if (balanceFromBilling == null) {
                return null;
            }
            return new BalanceDto(balanceFromBilling.amount(), balanceFromBilling.currency());
        } catch (Exception exception) {
            LOGGER.warn("Failed to get balance from Billing for account {}", billingAccountId, exception);
            return null;
        }
    }

    private TariffDto getTariffBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return null;
        }
        try {
            BillingTariff tariffFromBilling = billingProfileProvider.getTariff(billingAccountId);
            if (tariffFromBilling == null) {
                return null;
            }
            return new TariffDto(
                    tariffFromBilling.id(),
                    tariffFromBilling.name(),
                    tariffFromBilling.description()
            );
        } catch (Exception exception) {
            LOGGER.warn("Failed to get tariff from Billing for account {}", billingAccountId, exception);
            return null;
        }
    }
}