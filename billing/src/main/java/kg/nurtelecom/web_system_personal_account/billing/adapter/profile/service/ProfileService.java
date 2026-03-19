package kg.nurtelecom.web_system_personal_account.billing.adapter.profile.service;

import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.payload.response.ProfileResponse;


import java.util.UUID;

public interface ProfileService {

    ProfileResponse getProfile(UUID userId);
}
