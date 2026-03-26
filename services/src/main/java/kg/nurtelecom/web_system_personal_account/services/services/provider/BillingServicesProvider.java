package kg.nurtelecom.web_system_personal_account.services.services.provider;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.client.BillingHttpClient;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceAvailableResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceEnabledResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceOperationResponse;
import kg.nurtelecom.web_system_personal_account.services.mapper.BillingServicesMapper;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceAvailableDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceOperationDto;
import kg.nurtelecom.web_system_personal_account.services.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BillingServicesProvider implements ServicesProvider {

    private final BillingHttpClient billingHttpClient;
    private final AuthUserRepository authUserRepository;
    private final BillingServicesMapper billingServicesMapper;

    @Override
    public List<ServiceCategoryDto> getCategoryServices(UUID userId) {
        List<BillingServiceCategoryResponse> billingCategories = billingHttpClient.getCategoryServices();
        return billingServicesMapper.toCategories(billingCategories);
    }

    @Override
    public List<ServiceAvailableDto> getAvailableServices(UUID userId) {
        String ban = resolveBan(userId);
        List<BillingServiceAvailableResponse> billingServices = billingHttpClient.getAvailableServices(ban);
        return billingServicesMapper.toAvailableServices(billingServices);
    }

    @Override
    public List<ServiceEnabledDto> getEnabledServices(UUID userId, int limit) {
        String ban = resolveBan(userId);
        List<BillingServiceEnabledResponse> billingServices = billingHttpClient.getEnabledServices(ban);
        return billingServicesMapper.toEnabledServices(billingServices).stream()
                .limit(limit)
                .toList();
    }

    @Override
    public ServiceOperationDto enableService(UUID userId, Long serviceId) {
        String ban = resolveBan(userId);
        BillingServiceOperationResponse billingOperation = billingHttpClient.enableService(ban, serviceId);
        return billingServicesMapper.toOperation(billingOperation, userId);
    }

    @Override
    public ServiceOperationDto disableService(UUID userId, Long serviceId) {
        String ban = resolveBan(userId);
        BillingServiceOperationResponse billingOperation = billingHttpClient.disableService(ban, serviceId);
        return billingServicesMapper.toOperation(billingOperation, userId);
    }

    private String resolveBan(UUID userId) {
        return authUserRepository.findById(userId)
                .map(AuthUserEntity::getBillingAccountId)
                .filter(ban -> ban != null && !ban.isBlank())
                .orElseThrow(() -> new IllegalStateException("BAN not found for userId=" + userId));
    }
}