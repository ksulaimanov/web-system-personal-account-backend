package kg.nurtelecom.web_system_personal_account.profile.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

@ConfigurationProperties(prefix = "dashboard.stub.billing")
@Validated
public record BillingStubProperties(
        String failBlock,

        BalanceStub balance,
        TariffStub tariff,
        List<ServiceStub> services,
        List<TransactionStub> transactions
) {
    public BillingStubProperties {
        if (failBlock == null) failBlock = "none";
        if (services == null) services = List.of();
        if (transactions == null) transactions = List.of();
    }

    public boolean shouldFail(String block) {
        return block.equalsIgnoreCase(failBlock);
    }

    public record BalanceStub(
            BigDecimal amount,
            String currency
    ) {}

    public record TariffStub(
            String id,
            String name,
            String description
    ) {}

    public record ServiceStub(
            String id,
            String name,
            String description,
            BigDecimal price,
            String currency
    ) {}

    public record TransactionStub(
            String id,
            String description,
            BigDecimal amount,
            String currency,
            String status
    ) {}
}
