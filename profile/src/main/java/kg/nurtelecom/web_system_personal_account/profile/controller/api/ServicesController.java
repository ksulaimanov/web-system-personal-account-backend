package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import kg.nurtelecom.web_system_personal_account.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.ServicesProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile/services")
@RequiredArgsConstructor
public class ServicesController {

    private final ServicesProvider servicesProvider;
    private final ProfileLimitsProperties profileLimitsProperties;

    @GetMapping
    public ResponseEntity<List<ActiveServiceDto>> getActiveServices() {
        UUID userId = resolveUserId();
        return ResponseEntity.ok(servicesProvider.getActiveServices(userId, profileLimitsProperties.services()));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
