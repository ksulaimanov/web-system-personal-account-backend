package kg.nurtelecom.web_system_personal_account.common.tariff_change;

import java.util.Optional;
import java.util.UUID;

public interface TariffChangePort {
    Optional<TariffChangeInfo> findActiveTariffChange(UUID userId);
}
