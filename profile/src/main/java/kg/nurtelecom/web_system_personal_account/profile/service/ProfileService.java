package kg.nurtelecom.web_system_personal_account.profile.service;

import kg.nurtelecom.web_system_personal_account.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.*;
import kg.nurtelecom.web_system_personal_account.profile.service.provider.BalanceProvider;
import kg.nurtelecom.web_system_personal_account.profile.service.provider.TariffChangeProvider;
import kg.nurtelecom.web_system_personal_account.profile.service.provider.TariffProvider;
import kg.nurtelecom.web_system_personal_account.profile.service.provider.TicketsProvider;
import kg.nurtelecom.web_system_personal_account.services.payload.response.ServiceEnabledDto;
import kg.nurtelecom.web_system_personal_account.services.provider.ServicesProvider;
import kg.nurtelecom.web_system_personal_account.transactions.payload.response.RecentTransactionsDto;
import kg.nurtelecom.web_system_personal_account.transactions.service.provider.TransactionsProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private static final String BLOCK_BALANCE = "balance";
    private static final String BLOCK_TARIFF = "tariff";
    private static final String BLOCK_SERVICES = "activeServices";
    private static final String BLOCK_TRANSACTIONS = "recentTransactions";
    private static final String BLOCK_TICKETS = "openTickets";
    private static final String BLOCK_TARIFF_CHANGE = "tariffChange";

    private final ProfileBlockFetcher profileBlockFetcher;

    private final BalanceProvider balanceProvider;
    private final TariffProvider tariffProvider;
    private final ServicesProvider servicesProvider;
    private final TransactionsProvider transactionsProvider;
    private final TicketsProvider ticketsProvider;
    private final TariffChangeProvider tariffChangeProvider;

    private final ProfileLimitsProperties profileLimitsProperties;

    public ProfileResponse getProfile(UUID userId, String language) {

        BalanceDto balance = profileBlockFetcher.getObjectBlock(
                BLOCK_BALANCE,
                () -> balanceProvider.getBalance(userId)
        );

        TariffDto tariff = profileBlockFetcher.getObjectBlock(
                BLOCK_TARIFF,
                () -> tariffProvider.getTariff(userId, language)
        );

        List<ServiceEnabledDto> activeServices = profileBlockFetcher.getListBlock(
                BLOCK_SERVICES,
                () -> servicesProvider.getEnabledServices(
                        userId,
                        profileLimitsProperties.services()
                )
        );

        List<RecentTransactionsDto> recentTransactions = profileBlockFetcher.getListBlock(
                BLOCK_TRANSACTIONS,
                () -> transactionsProvider.getTransactions(
                        userId,
                        LocalDate.now().minusDays(30),
                        LocalDate.now(),
                        PageRequest.of(0, 20)
                ).items()
        );

        List<OpenTicketDto> openTickets = profileBlockFetcher.getListBlock(
                BLOCK_TICKETS,
                () -> ticketsProvider.getOpenTickets(
                        userId,
                        profileLimitsProperties.tickets()
                )
        );

        TariffChangeDto tariffChange = profileBlockFetcher.getObjectBlock(
                BLOCK_TARIFF_CHANGE,
                () -> tariffChangeProvider.getTariffChange(userId)
        );

        return new ProfileResponse(
                balance,
                tariff,
                activeServices,
                recentTransactions,
                openTickets,
                tariffChange
        );
    }
}
