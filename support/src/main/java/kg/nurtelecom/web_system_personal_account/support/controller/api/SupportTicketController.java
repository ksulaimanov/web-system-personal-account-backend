package kg.nurtelecom.web_system_personal_account.support.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.support.payload.request.SupportTicketCreateRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketDetailResponse;
import kg.nurtelecom.web_system_personal_account.support.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/support/tickets")
@RequiredArgsConstructor
public class SupportTicketController {

    private final SupportTicketService service;

    @PostMapping
    public ResponseEntity<Map<String, UUID>> createTicket(@Valid @RequestBody SupportTicketCreateRequest request) {
        UUID userId = resolveUserId();
        UUID ticketId = service.createTicket(userId, request);

        return ResponseEntity.ok(Map.of("ticketId", ticketId));
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<SupportTicketDetailResponse> getTicketDetail(@PathVariable UUID ticketId) {
        UUID userId = resolveUserId();

        return ResponseEntity.ok(service.getTicketDetail(userId, ticketId));
    }

    private UUID resolveUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}