package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffPlanResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.TariffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile/tariff")
public class TariffController {

    private final TariffService tariffService;

    @GetMapping
    public ResponseEntity<TariffDto> getCurrentTariff() {
        UUID userId = resolveUserId();

        TariffDto tariff = tariffService.getCurrentTariff(userId);

        if (tariff == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(tariff);
    }

    @GetMapping("/available")
    public ResponseEntity<List<TariffPlanResponse>> getAvailablePricePlans() {
        UUID userId = resolveUserId();

        return ResponseEntity.ok(tariffService.getAvailableTariffPlans(userId));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
