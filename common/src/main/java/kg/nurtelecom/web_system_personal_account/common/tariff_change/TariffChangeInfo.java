package kg.nurtelecom.web_system_personal_account.common.tariff_change;

import java.time.Instant;

public record TariffChangeInfo(
        TariffOperationStatus status,
        String requestedTariffId,
        Instant startedAt,
        String lastError
) {
    public static TariffChangeInfo processing(String requestedTariffId, Instant startedAt) {
        return new TariffChangeInfo(TariffOperationStatus.PROCESSING, requestedTariffId, startedAt, null);
    }

    public static TariffChangeInfo failed(String requestedTariffId, Instant startedAt, String lastError) {
        return new TariffChangeInfo(TariffOperationStatus.FAILED, requestedTariffId, startedAt, lastError);
    }
}
