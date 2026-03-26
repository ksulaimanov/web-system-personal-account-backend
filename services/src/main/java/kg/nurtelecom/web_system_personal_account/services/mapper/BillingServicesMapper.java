package kg.nurtelecom.web_system_personal_account.services.mapper;

import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceAvailableResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceEnabledResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceOperationResponse;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceAvailableDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceOperationDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor;

@Component
public class BillingServicesMapper {

    public List<ServiceEnabledDto> toEnabledServices(List<BillingServiceEnabledResponse> billingServices) {
        if (billingServices == null || billingServices.isEmpty()) {
            return List.of();
        }
        return billingServices.stream()
                .map(this::toEnabledService)
                .toList();
    }

    public List<ServiceAvailableDto> toAvailableServices(List<BillingServiceAvailableResponse> billingServices) {
        if (billingServices == null || billingServices.isEmpty()) {
            return List.of();
        }
        return billingServices.stream()
                .map(this::toAvailableService)
                .toList();
    }

    public List<ServiceCategoryDto> toCategories(List<BillingServiceCategoryResponse> billingCategories) {
        if (billingCategories == null || billingCategories.isEmpty()) {
            return List.of();
        }
        return billingCategories.stream()
                .map(this::toCategory)
                .toList();
    }

    public ServiceOperationDto toEnableOperation(BillingServiceOperationResponse billingOperation) {
        return new ServiceOperationDto(
                billingOperation.id(),
                billingOperation.serviceId(),
                billingOperation.userId(),
                true,
                LocalDateTime.now()
        );
    }

    public ServiceOperationDto toDisableOperation(BillingServiceOperationResponse billingOperation) {
        return new ServiceOperationDto(
                billingOperation.id(),
                billingOperation.serviceId(),
                billingOperation.userId(),
                false,
                LocalDateTime.now()
        );
    }

    private ServiceEnabledDto toEnabledService(BillingServiceEnabledResponse billingService) {
        return new ServiceEnabledDto(
                toStringId(billingService.id()),
                billingService.title(),
                billingService.subTitle(),
                toMajorCost(billingService.cost()),
                billingService.categoryId()
        );
    }

    private ServiceAvailableDto toAvailableService(BillingServiceAvailableResponse billingService) {
        return new ServiceAvailableDto(
                toStringId(billingService.id()),
                billingService.title(),
                billingService.subTitle(),
                toMajorCost(billingService.cost()),
                billingService.categoryId()
        );
    }

    private ServiceCategoryDto toCategory(BillingServiceCategoryResponse billingCategory) {
        return new ServiceCategoryDto(
                toStringId(billingCategory.id()),
                billingCategory.title(),
                billingCategory.displayOrder()
        );
    }

    private BigDecimal toMajorCost(Long costMinorUnits) {
        long minorUnits = costMinorUnits == null ? 0L : costMinorUnits;
        return toMajor(Math.abs(minorUnits));
    }

    private String toStringId(Long id) {
        return id == null ? null : String.valueOf(id);
    }
}