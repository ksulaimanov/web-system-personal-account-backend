package kg.nurtelecom.web_system_personal_account.services.provider;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceAvailableDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceCategoryDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceOperationDto;

public interface ServicesProvider {

    List<ServiceAvailableDto> getAvailableServices(UUID userId);

    List<ServiceCategoryDto> getCategoryServices(UUID userId);

    List<ServiceEnabledDto> getEnabledServices(UUID userId, int limit);

    ServiceOperationDto enableService(UUID userId, Long serviceId);

    ServiceOperationDto disableService(UUID userId, Long serviceId);
}
