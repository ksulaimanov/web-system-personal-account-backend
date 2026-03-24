package kg.nurtelecom.web_system_personal_account.services.mapper;

import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceCategoryResponse;
import kg.nurtelecom.web_system_personal_account.billing.payload.response.BillingServiceResponse;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceCategory;
import kg.nurtelecom.web_system_personal_account.services.domain.ServiceItem;
import kg.nurtelecom.web_system_personal_account.services.domain.ServicesResponse;

import java.util.List;

public interface BillingServicesMapper {

    List<ServiceItem> toConnectedServices(List<BillingServiceResponse> billing);

    List<ServiceItem> toAvailableServices(List<BillingServiceResponse> billing);

    List<ServiceCategory> toCategories(List<BillingServiceCategoryResponse> billing);

    ServicesResponse toResponse(
            List<BillingServiceResponse> connected,
            List<BillingServiceResponse> available,
            List<BillingServiceCategoryResponse> categories
    );
}
