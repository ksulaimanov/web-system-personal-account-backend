package kg.nurtelecom.web_system_personal_account.profile.service.provider;

import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.common.tariff_change.TariffChangeInfo;
import kg.nurtelecom.web_system_personal_account.common.tariff_change.TariffChangePort;
import kg.nurtelecom.web_system_personal_account.profile.enums.TariffChangeStatus;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffChangeDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.TariffChangeProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxTariffChangeProvider implements TariffChangeProvider {

    private final TariffChangePort tariffChangePort;

    @Override
    public TariffChangeDto getTariffChange(UUID userId) {
        return tariffChangePort
                .findActiveTariffChange(userId)
                .map(this::toDto)
                .orElse(null);
    }

    private TariffChangeDto toDto(TariffChangeInfo info) {
        TariffChangeStatus status =
                switch (info.status()) {
                    case PROCESSING -> TariffChangeStatus.PROCESSING;
                    case FAILED -> TariffChangeStatus.FAILED;
                };

        return new TariffChangeDto(
                status,
                info.requestedTariffId(),
                info.startedAt(),
                info.lastError()
        );
    }
}