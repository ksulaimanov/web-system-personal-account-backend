package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

public enum OutboxEventType {

    TARIFF_CHANGE_REQUESTED("tariff.change.requested"),
    TICKET_CREATE_IN_JIRA("ticket.create_in_jira"),
    SUPPORTED_EVENT_TYPE("tariff.change.requested");

    private final String value;

    OutboxEventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
