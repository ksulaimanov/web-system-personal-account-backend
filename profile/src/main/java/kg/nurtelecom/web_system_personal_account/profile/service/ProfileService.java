package kg.nurtelecom.web_system_personal_account
        .profile.service;

import java.util.List;
import java.util.UUID;
import kg.nurtelecom.web_system_personal_account.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.profile.service.dashboard.DashboardBlockFetcher;
import kg.nurtelecom.web_system_personal_account.profile.service.dashboard.provider.TicketsProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private static final String OPEN_TICKETS_BLOCK = "openTickets";

    private final DashboardBlockFetcher dashboardBlockFetcher;
    private final TicketsProvider ticketsProvider;
    private final ProfileLimitsProperties profileLimitsProperties;

    public ProfileResponse getProfile(UUID userId) {
        List<OpenTicketDto> openTickets = dashboardBlockFetcher.getListBlock(
                OPEN_TICKETS_BLOCK,
                () -> ticketsProvider.getOpenTickets(
                        userId,
                        profileLimitsProperties.tickets()
                )
        );

        return new ProfileResponse(
                null,
                null,
                List.of(),
                List.of(),
                openTickets,
                null
        );
    }
}
