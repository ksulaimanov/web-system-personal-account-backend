package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handlers;

public enum OutboxEventType {

    TARIFF_CHANGE_REQUESTED("tariff.change.requested"),
    TICKET_CREATE_IN_JIRA("ticket.create_in_jira");

    private final String value;

    OutboxEventType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
