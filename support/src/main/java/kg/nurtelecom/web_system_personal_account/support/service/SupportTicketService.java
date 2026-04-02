package kg.nurtelecom.web_system_personal_account.support.service;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.support.payload.request.SupportTicketCreateRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.request.TicketRatingRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketDetailsResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketListItemResponse;

public interface SupportTicketService {

    UUID createTicket(UUID userId, SupportTicketCreateRequest request);

    SupportTicketDetailsResponse getTicketStatus(UUID userId, UUID ticketId);

    List<SupportTicketListItemResponse> getUserTickets(UUID userId);

    void rateTicket(UUID userId, UUID ticketId, TicketRatingRequest request);
}
