package kg.nurtelecom.web_system_personal_account.profile.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingActiveService;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingBalance;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingProfileProvider;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingTariff;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.BillingTransaction;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.config.ProfileLimitsProperties;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.mapper.SupportTicketProfileMapper;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.payload.response.ProfileResponse;
import kg.nurtelecom.web_system_personal_account.billing.adapter.profile.service.ProfileService;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEvent;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxStatus;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.TariffChangeProfileRepository;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.handler.TariffChangeRequestedPayload;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.ActiveServiceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.BalanceDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.OpenTicketDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.RecentTransactionDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.TariffChangeDto;
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.TariffDto;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileAggregationService implements ProfileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProfileAggregationService.class);
    private static final int FIRST_PAGE_INDEX = 0;
    private static final List<String> OPEN_TICKET_STATUSES = List.of("OPEN", "IN_PROGRESS");
    private static final String TARIFF_CHANGE_EVENT_TYPE = "tariff.change.requested";

    private final SupportTicketRepository supportTicketRepository;
    private final SupportTicketProfileMapper supportTicketProfileMapper;
    private final AuthUserRepository authUserRepository;
    private final BillingProfileProvider billingProfileProvider;
    private final ProfileLimitsProperties profileLimitsProperties;
    private final ObjectMapper objectMapper;
    private final TariffChangeProfileRepository tariffChangeProfileRepository;
    private final TariffChangeProfileMapper tariffChangeProfileMapper;
    private final ProfileBlockFetcher profileBlockFetcher;

    @Override
    public ProfileResponse getProfile(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId must not be null");
        }

        String billingAccountId = this.resolveBillingAccountId(userId);

        BalanceDto balance = this.profileBlockFetcher.getObjectBlock(
                "balance",
                () -> this.buildBalanceBlock(billingAccountId)
        );

        TariffDto tariff = this.profileBlockFetcher.getObjectBlock(
                "tariff",
                () -> this.buildTariffBlock(billingAccountId)
        );

        List<ActiveServiceDto> activeServices = this.profileBlockFetcher.getListBlock(
                "activeServices",
                () -> this.buildActiveServicesBlock(billingAccountId)
        );

        List<RecentTransactionDto> recentTransactions = this.profileBlockFetcher.getListBlock(
                "recentTransactions",
                () -> this.buildRecentTransactionsBlock(billingAccountId)
        );

        List<OpenTicketDto> openTickets = this.profileBlockFetcher.getListBlock(
                "openTickets",
                () -> this.buildOpenTicketsBlock(userId)
        );

        TariffChangeDto tariffChange = this.profileBlockFetcher.getObjectBlock(
                "tariffChange",
                () -> this.buildTariffChangeBlock(userId)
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

    private String resolveBillingAccountId(UUID userId) {
        return this.authUserRepository.findById(userId)
                .map(authUser -> authUser.getBillingAccountId())
                .orElse(null);
    }

    private BalanceDto buildBalanceBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return null;
        }

        BillingBalance balanceFromBilling = this.billingProfileProvider.getBalance(billingAccountId);
        if (balanceFromBilling == null) {
            return null;
        }

        return new BalanceDto(balanceFromBilling.amount(), balanceFromBilling.currency());
    }

    private TariffDto buildTariffBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return null;
        }

        BillingTariff tariffFromBilling = this.billingProfileProvider.getTariff(billingAccountId);
        if (tariffFromBilling == null) {
            return null;
        }

        return new TariffDto(
                tariffFromBilling.id(),
                tariffFromBilling.name(),
                tariffFromBilling.description()
        );
    }

    private List<ActiveServiceDto> buildActiveServicesBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return List.of();
        }

        int servicesLimit = this.profileLimitsProperties.services();
        List<BillingActiveService> activeServicesFromBilling = this.billingProfileProvider
                .getActiveServices(billingAccountId, servicesLimit);

        if (activeServicesFromBilling == null || activeServicesFromBilling.isEmpty()) {
            return List.of();
        }

        return activeServicesFromBilling.stream()
                .filter(activeService -> activeService != null)
                .map(this::mapActiveService)
                .collect(Collectors.toList());
    }

    private ActiveServiceDto mapActiveService(BillingActiveService activeService) {
        return new ActiveServiceDto(
                activeService.id(),
                activeService.name(),
                activeService.description(),
                activeService.price(),
                activeService.currency()
        );
    }

    private List<RecentTransactionDto> buildRecentTransactionsBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return List.of();
        }

        int transactionsLimit = this.profileLimitsProperties.transactions();
        List<BillingTransaction> transactionsFromBilling = this.billingProfileProvider
                .getRecentTransactions(billingAccountId, transactionsLimit);

        if (transactionsFromBilling == null || transactionsFromBilling.isEmpty()) {
            return List.of();
        }

        return transactionsFromBilling.stream()
                .filter(transaction -> transaction != null)
                .map(this::mapTransaction)
                .collect(Collectors.toList());
    }

    private RecentTransactionDto mapTransaction(BillingTransaction transaction) {
        return new RecentTransactionDto(
                transaction.id(),
                transaction.occurredAt(),
                transaction.description(),
                transaction.amount(),
                transaction.currency(),
                transaction.status()
        );
    }

    private List<OpenTicketDto> buildOpenTicketsBlock(UUID userId) {
        int ticketsLimit = this.profileLimitsProperties.tickets();

        List<SupportTicket> supportTickets = this.supportTicketRepository.findOpenByUserId(
                userId,
                OPEN_TICKET_STATUSES,
                PageRequest.of(FIRST_PAGE_INDEX, ticketsLimit)
        );

        if (supportTickets == null || supportTickets.isEmpty()) {
            return List.of();
        }

        List<OpenTicketDto> mappedTickets = this.supportTicketProfileMapper
                .mapToOpenTicketDtoList(supportTickets);

        return mappedTickets == null ? List.of() : List.copyOf(mappedTickets);
    }

    private TariffChangeDto buildTariffChangeBlock(UUID userId) {
        List<OutboxStatus> outboxStatusesForQuery = Arrays.asList(
                OutboxStatus.PENDING,
                OutboxStatus.FAILED
        );

        Optional<OutboxEvent> latestTariffChangeEvent = this.tariffChangeProfileRepository
                .findLatestByUserAndStatuses(
                        userId,
                        TARIFF_CHANGE_EVENT_TYPE,
                        outboxStatusesForQuery
                );

        if (latestTariffChangeEvent.isEmpty()) {
            return null;
        }

        OutboxEvent tariffChangeEvent = latestTariffChangeEvent.get();
        TariffChangeRequestedPayload tariffChangePayload =
                this.parseTariffChangePayload(tariffChangeEvent);

        if (tariffChangePayload == null) {
            return null;
        }

        boolean isOperationInProgress = OutboxStatus.PENDING.equals(
                tariffChangeEvent.getStatus()
        );

        return this.tariffChangeProfileMapper.mapToTariffChangeDto(
                tariffChangeEvent,
                tariffChangePayload,
                isOperationInProgress
        );
    }

    private TariffChangeRequestedPayload parseTariffChangePayload(OutboxEvent outboxEvent) {
        try {
            return this.objectMapper.readValue(
                    outboxEvent.getPayload(),
                    TariffChangeRequestedPayload.class
            );
        } catch (Exception failure) {
            LOGGER.warn(
                    "Failed to parse tariff change payload, block=tariffChange, exceptionType={}",
                    failure.getClass().getSimpleName()
            );
            return null;
        }
    }
}