package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import jakarta.validation.Valid;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;
import kg.nurtelecom.web_system_personal_account.profile.payload.request.TariffChangeRequest;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.TariffChangeRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class TariffChangeRequestController {

    private final TariffChangeRequestService tariffChangeRequestService;

    @PostMapping("/tariff-change-requests")
    public ResponseEntity<TariffChangeResponse> initiateTariffChange(
            @RequestBody @Valid TariffChangeRequest tariffChangeRequest
    ) {
        UUID authenticatedUserId = resolveAuthenticatedUserId();

        UUID operationId = tariffChangeRequestService.initiateTariffChange(
                authenticatedUserId,
                tariffChangeRequest.tariffId()
        );

        TariffChangeResponse tariffChangeResponse = new TariffChangeResponse(
                operationId,
                TariffChangeStatus.PROCESSING
        );

        return ResponseEntity.accepted().body(tariffChangeResponse);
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