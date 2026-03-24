package kg.nurtelecom.web_system_personal_account.services.domain;

import java.util.List;

public record ServicesResponse(
        List<ServiceItem> connectedServices,
        List<ServiceItem> availableServices,
        List<ServiceCategory> categories
) {
}
