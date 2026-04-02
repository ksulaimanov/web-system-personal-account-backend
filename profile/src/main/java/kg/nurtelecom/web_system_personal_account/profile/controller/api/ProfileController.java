package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<ProfileResponse> getProfile(String language) {

        UUID userId = (UUID) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        ProfileResponse response = profileService.getProfile(userId, language);

        return ResponseEntity.ok(response);
    }

}
