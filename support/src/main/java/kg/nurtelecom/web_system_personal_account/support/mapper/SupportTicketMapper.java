package kg.nurtelecom.web_system_personal_account.support.mapper;

import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketListItemResponse;
import kg.nurtelecom.web_system_personal_account.support.payload.response.SupportTicketStatusResponse;
import org.springframework.stereotype.Component;

@Component
public class SupportTicketMapper {

    public SupportTicketStatusResponse toSupportTicketStatusResponse(SupportTicket ticket) {
        return new SupportTicketStatusResponse(
                ticket.getTicketId(),
                ticket.getJiraIssueKey(),
                ticket.getStatus(),
                ticket.getResolution()
        );
    }

    public SupportTicketListItemResponse toSupportTicketListItemResponse(SupportTicket ticket) {
        return new SupportTicketListItemResponse(
                ticket.getTicketId(),
                ticket.getSubject(),
                ticket.getStatus(),
                ticket.getJiraIssueKey(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
