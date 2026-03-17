package kg.nurtelecom.web_system_personal_account.profile.mapper;


import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingActiveService;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingBalance;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingProfileProvider;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingTariff;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.service.ProfileService;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.TariffDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Collectors;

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
        List<ActiveServiceDto> activeServices = getActiveServicesBlock(billingAccountId);
        return new ProfileResponse(
                balance,
                tariff,
                activeServices,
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
        } catch (Exception failure) {
            LOGGER.warn("Failed to get balance from Billing for account {}", billingAccountId, failure);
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
        } catch (Exception failure) {
            LOGGER.warn("Failed to get tariff from Billing for account {}", billingAccountId, failure);
            return null;
        }
    }

    private List<ActiveServiceDto> getActiveServicesBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return Collections.emptyList();
        }
        int servicesLimit = profileLimitsProperties.services();
        try {
            List<BillingActiveService> activeServicesFromBilling = billingProfileProvider
                    .getActiveServices(billingAccountId, servicesLimit);
            if (activeServicesFromBilling == null || activeServicesFromBilling.isEmpty()) {
                return Collections.emptyList();
            }
            return activeServicesFromBilling.stream()
                    .filter(activeService -> activeService != null)
                    .map(activeService -> mapActiveService(activeService))
                    .collect(Collectors.toList());
        } catch (Exception failure) {
            LOGGER.warn("Failed to get active services from Billing for account {}", billingAccountId, failure);
            return Collections.emptyList();
        }
    }

    private ActiveServiceDto mapActiveService(BillingActiveService activeService) {
        return new ActiveServiceDto(
                activeService.id(),
                activeService.name(),
                activeService.description(),
                activeService.price(),
                activeService.currency()
        );
    }
}