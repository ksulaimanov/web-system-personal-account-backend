package kg.nurtelecom.web_system_personal_account.services.mapper;

import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceResponse;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceCategory;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

import static kg.nurtelecom.web_system_personal_account.billing.util.BillingMoneyUtils.toMajor;

@Component
public class BillingServiceItemMapper {

    private static final String CURRENCY_KGS = "KGS";

    public List<ServiceItem> mapAll(
            List<BillingServiceResponse> billingServices,
            boolean defaultEnabledWhenAbsent
    ) {
        if (billingServices == null || billingServices.isEmpty()) {
            return List.of();
        }
        return billingServices.stream()
                .map(billingService -> map(billingService, defaultEnabledWhenAbsent))
                .toList();
    }

    public ServiceItem map(BillingServiceResponse billingService, boolean defaultEnabledWhenAbsent) {
        BigDecimal priceMajorUnits = priceInMajorUnits(billingService.cost());
        boolean enabled = resolveEnabled(billingService, defaultEnabledWhenAbsent);
        return new ServiceItem(
                String.valueOf(billingService.id()),
                billingService.title(),
                billingService.subTitle(),
                priceMajorUnits,
                CURRENCY_KGS,
                categoryIdAsString(billingService.categoryId()),
                enabled,
                billingService.displayOrder(),
                billingService.serviceId(),
                billingService.userId(),
                billingService.creationDateTime()
        );
    }
    private boolean resolveEnabled(BillingServiceResponse billingService, boolean defaultWhenAbsent) {
        Boolean explicitFlag = billingService.isEnabled();
        return explicitFlag != null ? explicitFlag : defaultWhenAbsent;
    }
    private BigDecimal priceInMajorUnits(Long costMinorUnits) {
        long minorUnits = costMinorUnits == null ? 0L : costMinorUnits;
        return toMajor(Math.abs(minorUnits));
    }
    private String categoryIdAsString(Long categoryId) {
        return categoryId == null ? null : String.valueOf(categoryId);
    }
}