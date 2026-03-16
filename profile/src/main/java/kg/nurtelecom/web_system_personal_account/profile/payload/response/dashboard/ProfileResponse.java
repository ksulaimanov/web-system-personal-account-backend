package kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard;

import java.util.List;

public record DashboardResponse(
        BalanceDto balance,
        TariffDto tariff,
        List<ActiveServiceDto> activeServices,
        List<RecentTransactionDto> recentTransactions,
        List<OpenTicketDto> openTickets,
        TariffChangeDto tariffChange
) {
        public DashboardResponse {
                activeServices = activeServices == null
                        ? List.of()
                        : List.copyOf(activeServices);

                recentTransactions = recentTransactions == null
                        ? List.of()
                        : List.copyOf(recentTransactions);

                openTickets = openTickets == null
                        ? List.of()
                        : List.copyOf(openTickets);
        }
}
