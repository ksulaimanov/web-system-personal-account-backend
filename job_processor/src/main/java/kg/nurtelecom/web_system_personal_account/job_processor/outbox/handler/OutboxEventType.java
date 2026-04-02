package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OutboxEventType {

    TARIFF_CHANGE_REQUESTED("tariff.change.requested"),
    TICKET_CREATE_IN_JIRA("ticket.create_in_jira"),
    TICKET_RATE_IN_JIRA("ticket.rate_in_jira"),
    SUPPORTED_EVENT_TYPE("supported.event.type"),;

    private final String value;
}