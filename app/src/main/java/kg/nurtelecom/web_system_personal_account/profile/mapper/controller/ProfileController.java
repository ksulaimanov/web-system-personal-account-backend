package kg.nurtelecom.web_system_personal_account.profile.mapper.controller;

import java.util.UUID;

import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<ProfileResponse> getProfile(UUID userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }
        ProfileResponse profileData = profileService.getProfile(userId);
        return ResponseEntity.ok(profileData);
    }
}