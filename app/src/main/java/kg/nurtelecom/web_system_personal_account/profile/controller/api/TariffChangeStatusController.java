package kg.nurtelecom.web_system_personal_account.profile.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.auth.redis.model.SessionEntry;
import kg.nurtelecom.web_system_personal_account.auth.security.SessionIdExtractor;
import kg.nurtelecom.web_system_personal_account.auth.service.SessionService;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeStatusResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.TariffChangeStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile/tariff-change-requests")
@RequiredArgsConstructor
public class TariffChangeStatusController {

    private final TariffChangeStatusService tariffChangeStatusService;
    private final SessionIdExtractor sessionIdExtractor;
    private final SessionService sessionService;

    @GetMapping("/{operationId}")
    public ResponseEntity<TariffChangeStatusResponse> getTariffChangeStatus(
            @PathVariable UUID operationId,
            HttpServletRequest request
    ) {
        String sessionId = this.sessionIdExtractor.extractSessionId(request);
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Пользователь не аутенцивирован"
            );
        }

        SessionEntry sessionEntry = this.sessionService.getSession(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Пользователь не аутенцивирован"
                ));

        TariffChangeStatusResponse response = this.tariffChangeStatusService.getStatus(
                operationId,
                sessionEntry.getUserId()
        );

        return ResponseEntity.ok(response);
    }
}