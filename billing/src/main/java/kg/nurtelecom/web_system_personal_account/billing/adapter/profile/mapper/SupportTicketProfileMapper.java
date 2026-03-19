package kg.nurtelecom.web_system_personal_account.billing.adapter.profile.mapper;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;

import java.util.List;


public interface SupportTicketProfileMapper {

    OpenTicketDto mapToOpenTicketDto(SupportTicket ticket);

    List<OpenTicketDto> mapToOpenTicketDtoList(List<SupportTicket> tickets);
}
