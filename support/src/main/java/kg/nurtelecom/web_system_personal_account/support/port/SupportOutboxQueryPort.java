package kg.nurtelecom.web_system_personal_account.support.port;

import java.util.UUID;

public interface SupportOutboxQueryPort {

    String resolveSyncStatus(UUID ticketId);
}

