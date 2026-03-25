package kg.nurtelecom.web_system_personal_account.services.services.provider;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceEnabledResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceOperationResponse;
import kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceAvailableDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceOperationDto;
import kg.nurtelecom.web_system_personal_account.services.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BillingServicesProvider implements ServicesProvider {

    private final BillingHttpClient billingHttpClient;
    private final AuthUserRepository authUserRepository;

    @Override
    public List<ServiceCategoryDto> getCategoryServices(UUID userId) {
        List<BillingServiceResponse> raw = billingHttpClient.getCategoryServices();

        if (raw == null || raw.isEmpty()) {
            return List.of();
        }

        return raw.stream()
                .map(s -> new ServiceCategoryDto(
                        String.valueOf(s.id()),
                        s.title(),
                        s.displayOrder()
                ))
                .toList();
    }


    @Override
    public List<ServiceAvailableDto> getAvailableServices(UUID userId) {
        String ban = resolveBan(userId);

        List<BillingServiceResponse> raw = billingHttpClient.getAvailableServices(ban);

        if (raw == null || raw.isEmpty()) {
            return List.of();
        }

        return raw.stream()
                .map(s -> new ServiceAvailableDto(
                        String.valueOf(s.id()),
                        s.title(),
                        s.subTitle(),
                        BillingMoneyUtils.toMajor(Math.abs(s.cost())),
                        s.categoryId()
                ))
                .toList();
    }

    @Override
    public List<ServiceEnabledDto> getActiveServices(UUID userId, int limit) {
        String ban = resolveBan(userId);

        List<BillingServiceEnabledResponse> services = billingHttpClient.getEnabledServices(ban);

        if (services == null || services.isEmpty()) {
            return List.of();
        }

        return services.stream()
                .limit(limit)
                .map(this::toEnabled)
                .toList();
    }

    @Override
    public ServiceOperationDto enableService(UUID userId, Long serviceId) {
        String ban = resolveBan(userId);

        BillingServiceOperationResponse services = billingHttpClient.enableService(ban, serviceId);

        return new ServiceOperationDto(
                services.id(),
                serviceId,
                userId,
                true,
                LocalDateTime.now()
        );
    }

    @Override
    public ServiceOperationDto disableService(UUID userId, Long serviceId) {
        String ban = resolveBan(userId);

        BillingServiceOperationResponse services = billingHttpClient.disableService(ban, serviceId);

        return new ServiceOperationDto(
                services.id(),
                serviceId,
                userId,
                false,
                LocalDateTime.now()
        );
    }

    private ServiceEnabledDto toEnabled(BillingServiceEnabledResponse service) {
        BigDecimal price = BillingMoneyUtils.toMajor(Math.abs(service.cost()));

        return new ServiceEnabledDto(
                String.valueOf(service.id()),
                service.title(),
                service.subTitle(),
                price,
                service.categoryId()
        );
    }

    @Override
    public ServiceOperationDto enableService(UUID userId, Long serviceId) {
        String ban = resolveBan(userId);
        BillingServiceResponse r = billingHttpClient.enableService(ban, serviceId);
        return toOperation(r, userId);
    }

    @Override
    public ServiceOperationDto disableService(UUID userId, Long serviceId) {
        String ban = resolveBan(userId);
        BillingServiceResponse r = billingHttpClient.disableService(ban, serviceId);
        return toOperation(r, userId);
    }

    private ServiceOperationDto toOperation(BillingServiceResponse r, UUID userId) {
        return new ServiceOperationDto(
                r.id(),
                r.serviceId(),
                userId,
                r.isEnabled(),
                r.creationDateTime()
        );
    }

    private String resolveBan(UUID userId) {
        return authUserRepository.findById(userId)
                .map(AuthUserEntity::getBillingAccountId)
                .filter(ban -> ban != null && !ban.isBlank())
                .orElseThrow(() -> new IllegalStateException("BAN not found for userId=" + userId));
    }
}
