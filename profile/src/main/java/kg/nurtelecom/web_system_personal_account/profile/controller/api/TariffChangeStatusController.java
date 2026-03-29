package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeStatusResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.TariffChangeStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/profile/tariff-change-requests")
@RequiredArgsConstructor
public class TariffChangeStatusController {

    private final TariffChangeStatusService tariffChangeStatusService;

    @GetMapping("/{operationId}")
    public ResponseEntity<TariffChangeStatusResponse> getTariffChangeStatus(
            @PathVariable("operationId") UUID operationId
    ) {
        UUID userId = (UUID) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        return ResponseEntity.ok(tariffChangeStatusService.getStatus(operationId, userId));
    }
}
