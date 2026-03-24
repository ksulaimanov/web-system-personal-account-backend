package kg.nurtelecom.web_system_personal_account.services.mapper;

import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceCategory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BillingServiceCategoryMapper {

    public List<ServiceCategory> mapAll(List<BillingServiceCategoryResponse> billingCategories) {
        if (billingCategories == null || billingCategories.isEmpty()) {
            return List.of();
        }
        return billingCategories.stream()
                .map(this::map)
                .toList();
    }

    public ServiceCategory map(BillingServiceCategoryResponse billingCategory) {
        return new ServiceCategory(
                String.valueOf(billingCategory.id()),
                billingCategory.title(),
                billingCategory.displayOrder()
        );
    }
}
