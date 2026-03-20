package kg.nurtelecom.web_system_personal_account.profile.service;

import java.util.UUID;

public interface TariffChangeRequestService {

    UUID initiateTariffChange(UUID userId, String tariffId);
}

