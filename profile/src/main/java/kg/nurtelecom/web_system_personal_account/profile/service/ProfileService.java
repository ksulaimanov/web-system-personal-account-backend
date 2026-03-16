package kg.nurtelecom.web_system_personal_account.profile.service;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.ProfileResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProfileService {

    public ProfileResponse getProfile(UUID userId) {
        return new ProfileResponse(
                null,
                null,
                List.of(),
                List.of(),
                List.of(),
                null
        );
    }
}
