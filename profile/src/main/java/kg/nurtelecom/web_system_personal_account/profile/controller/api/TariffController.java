package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.TariffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile/tariff")
public class TariffController {

    private final TariffService tariffService;

    @GetMapping
    public ResponseEntity<TariffDto> getCurrentTariff(
            @RequestHeader(name = "Accept-Language", defaultValue = "RU") String language
    ) {
        UUID userId = resolveAuthenticatedUserId();

        TariffDto tariff = tariffService.getCurrentTariff(userId, language);

        if (tariff == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(tariff);
    }

    @GetMapping("/available")
    public ResponseEntity<List<TariffPlanResponse>> getAvailablePricePlans(
            @RequestHeader(name = "Accept-Language", defaultValue = "RU") String language
    ) {
        UUID userId = resolveAuthenticatedUserId();

        return ResponseEntity.ok(tariffService.getAvailableTariffPlans(userId, language));
    }

    private UUID resolveAuthenticatedUserId() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof UUID userId) {
            return userId;
        }

        throw new IllegalArgumentException("Invalid principal type");
    }
}
