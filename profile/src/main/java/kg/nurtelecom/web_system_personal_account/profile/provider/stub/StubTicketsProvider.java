package kg.nurtelecom.web_system_personal_account
        .profile.provider.stub;

import kg.nurtelecom.web_system_personal_account
        .profile.payload.response.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account
        .profile.provider.TicketsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Profile("stub")
public class StubTicketsProvider implements TicketsProvider {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(StubTicketsProvider.class);


    @Override
    public List<OpenTicketDto> getOpenTickets(
            UUID userId,
            int limit) {

        LOGGER.debug(
                "Stub: returning empty tickets"
                        + " for userId={}, limit={}",
                userId,
                limit
        );
        return List.of();
    }
}

