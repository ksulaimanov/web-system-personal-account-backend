package kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TariffChangeRequestedPayload {
    private String ban;
    private String tariffPlanId;
}
