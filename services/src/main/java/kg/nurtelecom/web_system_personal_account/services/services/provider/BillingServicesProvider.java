package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceResponse;
import kg.nurtelecom.web_system_personal_account.profile.enums.ProfileCurrency;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor;

@Component
@RequiredArgsConstructor
public class BillingServicesProvider implements ServicesProvider {

    private final BillingHttpClient billingHttpClient;
    private final AuthUserRepository authUserRepository;

    @Override
    public List<ActiveServiceDto> getActiveServices(UUID userId, int limit) {
        String ban = resolveBan(userId);

        List<BillingServiceResponse> services = billingHttpClient.getEnabledServices(ban);

        if (services == null || services.isEmpty()) {
            return List.of();
        }

        return services.stream()
                .limit(limit)
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<ServiceCategoryDto> getAvailableServices(UUID userId) {
        String ban = resolveBan(userId);

        List<BillingServiceResponse> services = billingHttpClient.getAvailableServices(ban);

        if (services == null || services.isEmpty()) {
            return List.of();
        }

        return services.stream()
                .map(this::toCategories)
                .toList();
    }

    private ServiceCategoryDto toCategories(BillingServiceResponse service) {
        BigDecimal price = toMajor(Math.abs(service.cost()));

        return new ServiceCategoryDto(
                String.valueOf(service.id()),
                service.title(),
                service.subTitle(),
                price,
                service.categoryId()
        );
    }

    private ActiveServiceDto toDto(BillingServiceResponse service) {
        BigDecimal price = toMajor(Math.abs(service.cost()));

        return new ActiveServiceDto(
                String.valueOf(service.id()),
                service.title(),
                service.subTitle(),
                price,
                ProfileCurrency.KGS
        );
    }

    private String resolveBan(UUID userId) {
        return authUserRepository.findById(userId)
                .map(AuthUserEntity::getBillingAccountId)
                .filter(ban -> ban != null && !ban.isBlank())
                .orElseThrow(() -> new IllegalStateException("BAN not found for userId=" + userId));
    }
}
