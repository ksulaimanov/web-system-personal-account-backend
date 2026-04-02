package kg.nurtelecom.web_system_personal_account.support.controller.api;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.support.payload.request.SupportTicketCreateRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.request.TicketRatingRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketDetailsResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketListItemResponse;
import kg.nurtelecom.web_system_personal_account.support.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/support/tickets")
@RequiredArgsConstructor
public class SupportTicketController {

    private final SupportTicketService service;

    @GetMapping
    public ResponseEntity<List<SupportTicketListItemResponse>> getTickets() {
        UUID userId = resolveAuthenticatedUserId();
        List<SupportTicketListItemResponse> userTickets = service.getUserTickets(userId);

        return ResponseEntity.ok(userTickets);
    }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> createTicket(@Valid @RequestBody SupportTicketCreateRequest request) {
        UUID userId = resolveAuthenticatedUserId();
        UUID ticketId = service.createTicket(userId, request);

        return ResponseEntity.ok(Map.of("ticketId", ticketId));
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<SupportTicketDetailsResponse> getTicketStatus(@PathVariable UUID ticketId) {
        UUID userId = resolveAuthenticatedUserId();

        return ResponseEntity.ok(service.getTicketStatus(userId, ticketId));
    }

    @PostMapping("/{ticketId}/rate")
    public ResponseEntity<Map<String, UUID>> rateTicket(
            @PathVariable UUID ticketId,
            @Valid @RequestBody TicketRatingRequest request) {
        UUID userId = resolveAuthenticatedUserId();
        service.rateTicket(userId, ticketId, request);

        return ResponseEntity.ok(Map.of("ticketId", ticketId));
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