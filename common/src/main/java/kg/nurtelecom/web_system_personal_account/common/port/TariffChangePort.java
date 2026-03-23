package kg.nurtelecom.web_system_personal_account.common.port;

import java.util.Optional;
import java.util.UUID;

public interface TariffChangePort {
    Optional<TariffChangeInfo> findActiveTariffChange(UUID userId);
}