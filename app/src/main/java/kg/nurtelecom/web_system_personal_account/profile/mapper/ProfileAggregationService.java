package kg.nurtelecom.web_system_personal_account.profile.mapper;


import com.fasterxml.jackson.databind.ObjectMapper;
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
import kg.nurtelecom.web_system_personal_account.profile.payload.response.dashboard.*;
import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import kg.nurtelecom.web_system_personal_account.support.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Arrays;
import java.util.UUID;
import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;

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

    @Override
    public ProfileResponse getProfile(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId must not be null");
        }
        String billingAccountId = resolveBillingAccountId(userId);
        BalanceDto balance = getBalanceBlock(billingAccountId);
        TariffDto tariff = getTariffBlock(billingAccountId);
        List<ActiveServiceDto> activeServices = getActiveServicesBlock(billingAccountId);
        List<RecentTransactionDto> recentTransactions = getRecentTransactionsBlock(billingAccountId);
        List<OpenTicketDto> openTickets = getOpenTicketsBlock(userId);
        TariffChangeDto tariffChange = getTariffChangeBlock(userId);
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
        return authUserRepository.findById(userId)
                .map(authUser -> authUser.getBillingAccountId())
                .orElse(null);
    }

    private BalanceDto getBalanceBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return null;
        }
        try {
            BillingBalance balanceFromBilling = billingProfileProvider.getBalance(billingAccountId);
            if (balanceFromBilling == null) {
                return null;
            }
            return new BalanceDto(balanceFromBilling.amount(), balanceFromBilling.currency());
        } catch (Exception failure) {
            LOGGER.warn("Failed to get balance from Billing for account {}", billingAccountId, failure);
            return null;
        }
    }

    private TariffDto getTariffBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return null;
        }
        try {
            BillingTariff tariffFromBilling = billingProfileProvider.getTariff(billingAccountId);
            if (tariffFromBilling == null) {
                return null;
            }
            return new TariffDto(
                    tariffFromBilling.id(),
                    tariffFromBilling.name(),
                    tariffFromBilling.description()
            );
        } catch (Exception failure) {
            LOGGER.warn("Failed to get tariff from Billing for account {}", billingAccountId, failure);
            return null;
        }
    }

    private List<ActiveServiceDto> getActiveServicesBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return Collections.emptyList();
        }
        int servicesLimit = profileLimitsProperties.services();
        try {
            List<BillingActiveService> activeServicesFromBilling = billingProfileProvider
                    .getActiveServices(billingAccountId, servicesLimit);
            if (activeServicesFromBilling == null || activeServicesFromBilling.isEmpty()) {
                return Collections.emptyList();
            }
            return activeServicesFromBilling.stream()
                    .filter(activeService -> activeService != null)
                    .map(activeService -> mapActiveService(activeService))
                    .collect(Collectors.toList());
        } catch (Exception failure) {
            LOGGER.warn("Failed to get active services from Billing for account {}", billingAccountId, failure);
            return Collections.emptyList();
        }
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

    private List<RecentTransactionDto> getRecentTransactionsBlock(String billingAccountId) {
        if (billingAccountId == null) {
            return Collections.emptyList();
        }
        int transactionsLimit = profileLimitsProperties.transactions();
        try {
            List<BillingTransaction> transactionsFromBilling = billingProfileProvider
                    .getRecentTransactions(billingAccountId, transactionsLimit);
            if (transactionsFromBilling == null || transactionsFromBilling.isEmpty()) {
                return Collections.emptyList();
            }
            return transactionsFromBilling.stream()
                    .filter(transaction -> transaction != null)
                    .map(transaction -> mapTransaction(transaction))
                    .collect(Collectors.toList());
        } catch (Exception failure) {
            LOGGER.warn("Failed to get transactions from Billing for account {}", billingAccountId, failure);
            return Collections.emptyList();
        }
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

    private List<OpenTicketDto> getOpenTicketsBlock(UUID userId) {
        try {
            int ticketsLimit = profileLimitsProperties.tickets();
            List<SupportTicket> supportTickets = supportTicketRepository
                    .findOpenByUserId(
                            userId,
                            OPEN_TICKET_STATUSES,
                            PageRequest.of(FIRST_PAGE_INDEX, ticketsLimit)
                    );
            if (supportTickets == null || supportTickets.isEmpty()) {
                return Collections.emptyList();
            }
            return supportTicketProfileMapper.mapToOpenTicketDtoList(supportTickets);
        } catch (Exception failure) {
            LOGGER.warn("Failed to get open support tickets for user {}", userId, failure);
            return Collections.emptyList();
        }
    }

    private TariffChangeDto getTariffChangeBlock(UUID userId) {
        try {
            List<OutboxStatus> outboxStatusesForQuery = Arrays.asList(OutboxStatus.PENDING, OutboxStatus.FAILED);
            Optional<OutboxEvent> latestTariffChangeEvent = tariffChangeProfileRepository
                    .findLatestByUserAndStatuses(
                            userId,
                            TARIFF_CHANGE_EVENT_TYPE,
                            outboxStatusesForQuery
                    );
            if (latestTariffChangeEvent.isEmpty()) {
                return null;
            }
            OutboxEvent tariffChangeEvent = latestTariffChangeEvent.get();
            TariffChangeRequestedPayload tariffChangePayload = parseTariffChangePayload(tariffChangeEvent);
            if (tariffChangePayload == null) {
                return null;
            }
            boolean isOperationInProgress = OutboxStatus.PENDING.equals(tariffChangeEvent.getStatus());
            return tariffChangeProfileMapper.mapToTariffChangeDto(
                    tariffChangeEvent, tariffChangePayload, isOperationInProgress);
        } catch (Exception failure) {
            LOGGER.warn("Failed to get tariff change info for user {}", userId, failure);
            return null;
        }
    }

    private TariffChangeRequestedPayload parseTariffChangePayload(OutboxEvent outboxEvent) {
        try {
            return objectMapper.readValue(outboxEvent.getPayload(), TariffChangeRequestedPayload.class);
        } catch (Exception failure) {
            LOGGER.warn("Failed to parse tariff change payload, eventId={}", outboxEvent.getEventId(), failure);
            return null;
        }
    }
}