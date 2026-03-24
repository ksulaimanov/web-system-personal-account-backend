package kg.nurtelecom.web_system_personal_account.services.mapper;

import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceResponse;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceCategory;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceItem;
import kg.nurtelecom.web_system_personal_account.services.domain.ServicesResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BillingServicesMapperDefault implements BillingServicesMapper {

    private final BillingServiceItemMapper serviceItemMapper;
    private final BillingServiceCategoryMapper serviceCategoryMapper;

    @Override
    public List<ServiceItem> toConnectedServices(List<BillingServiceResponse> billing) {
        return serviceItemMapper.mapAll(billing, true);
    }

    @Override
    public List<ServiceItem> toAvailableServices(List<BillingServiceResponse> billing) {
        return serviceItemMapper.mapAll(billing, false);
    }

    @Override
    public List<ServiceCategory> toCategories(List<BillingServiceCategoryResponse> billing) {
        return serviceCategoryMapper.mapAll(billing);
    }

    @Override
    public ServicesResponse toResponse(
            List<BillingServiceResponse> connected,
            List<BillingServiceResponse> available,
            List<BillingServiceCategoryResponse> categories
    ) {
        return new ServicesResponse(
                toConnectedServices(connected),
                toAvailableServices(available),
                toCategories(categories)
        );
    }
}
