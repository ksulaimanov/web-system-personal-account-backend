package kg.nurtelecom.web_system_personal_account.profile.payload.response;

import java.util.List;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;

public record ProfileResponse(
        BalanceDto balance,
        TariffDto tariff,
        List<ServiceEnabledDto> activeServices,
        List<RecentTransactionsDto> recentTransactions,
        List<OpenTicketDto> openTickets,
        TariffChangeDto tariffChange
) {
    public ProfileResponse {
        activeServices = activeServices == null ?
                List.of() :
                List.copyOf(activeServices);

        recentTransactions = recentTransactions == null ?
                List.of() :
                List.copyOf(recentTransactions);

        openTickets = openTickets == null ?
                List.of() :
                List.copyOf(openTickets);
    }
}
