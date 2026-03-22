package kg.nurtelecom.web_system_personal_account
        .profile.service;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.TariffDto;
import kg.nurtelecom.web_system_personal_account.profile.provider.BalanceProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.ServicesProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.TariffProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.TicketsProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.TransactionsProvider;
import kg.nurtelecom.web_system_personal_account.profile.service.dashboard.DashboardBlockFetcher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private static final String BLOCK_BALANCE      = "balance";
    private static final String BLOCK_TARIFF       = "tariff";
    private static final String BLOCK_SERVICES     = "activeServices";
    private static final String BLOCK_TRANSACTIONS = "recentTransactions";
    private static final String BLOCK_TICKETS      = "openTickets";

    private final DashboardBlockFetcher dashboardBlockFetcher;

    private final BalanceProvider balanceProvider;
    private final TariffProvider tariffProvider;
    private final ServicesProvider servicesProvider;
    private final TransactionsProvider transactionsProvider;
    private final TicketsProvider ticketsProvider;

    private final ProfileLimitsProperties profileLimitsProperties;

    public ProfileResponse getProfile(UUID userId) {

        BalanceDto balance = dashboardBlockFetcher.getObjectBlock(
                BLOCK_BALANCE,
                () -> balanceProvider.getBalance(userId)
        );

        TariffDto tariff = dashboardBlockFetcher.getObjectBlock(
                BLOCK_TARIFF,
                () -> tariffProvider.getTariff(userId)
        );

        List<ActiveServiceDto> activeServices = dashboardBlockFetcher.getListBlock(
                BLOCK_SERVICES,
                () -> servicesProvider.getActiveServices(
                        userId,
                        profileLimitsProperties.services()
                )
        );

        List<RecentTransactionDto> recentTransactions = dashboardBlockFetcher.getListBlock(
                BLOCK_TRANSACTIONS,
                () -> transactionsProvider.getRecentTransactions(
                        userId,
                        profileLimitsProperties.transactions()
                )
        );

        List<OpenTicketDto> openTickets = dashboardBlockFetcher.getListBlock(
                BLOCK_TICKETS,
                () -> ticketsProvider.getOpenTickets(
                        userId,
                        profileLimitsProperties.tickets()
                )
        );

        return new ProfileResponse(
                balance,
                tariff,
                activeServices,
                recentTransactions,
                openTickets,
                null
        );
    }
}
