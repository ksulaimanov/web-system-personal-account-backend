package kg.nurtelecom.web_system_personal_account.profile.provider;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ServiceCategoryDto;

import java.util.List;
import java.util.UUID;

public interface ServicesProvider {

    List<ActiveServiceDto> getActiveServices(UUID userId, int limit);
    List<ServiceCategoryDto> getAvailableServices(UUID userId);
}
