package kg.nurtelecom.web_system_personal_account.support.service;

import kg.nurtelecom.web_system_personal_account.support.payload.request.SupportTicketCreateRequest;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketDetailResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketStatusResponse;

import java.util.UUID;

public interface SupportTicketService {

    UUID createTicket(UUID userId, SupportTicketCreateRequest request);

    SupportTicketStatusResponse getTicketStatus(UUID userId, UUID ticketId);

    SupportTicketDetailResponse getTicketDetail(UUID userId, UUID ticketId);
}