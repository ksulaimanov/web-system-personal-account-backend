package kg.nurtelecom.web_system_personal_account
        .profile.service;

import kg.nurtelecom.web_system_personal_account.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.profile.provider.BalanceProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.ServicesProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.TariffProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.TicketsProvider;
import kg.nurtelecom.web_system_personal_account.profile.provider.TransactionsProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProfileService {

    private final BalanceProvider balanceProvider;
    private final TariffProvider tariffProvider;
    private final ServicesProvider servicesProvider;
    private final TransactionsProvider transactionsProvider;
    private final TicketsProvider ticketsProvider;


    public ProfileService(
            BalanceProvider balanceProvider,
            TariffProvider tariffProvider,
            ServicesProvider servicesProvider,
            TransactionsProvider transactionsProvider,
            TicketsProvider ticketsProvider) {

        this.balanceProvider = balanceProvider;
        this.tariffProvider = tariffProvider;
        this.servicesProvider = servicesProvider;
        this.transactionsProvider = transactionsProvider;
        this.ticketsProvider = ticketsProvider;
    }


    public ProfileResponse getProfile(UUID userId) {
        return new ProfileResponse(
                null,
                null,
                List.of(),
                List.of(),
                List.of(),
                null
        );
    }
}
