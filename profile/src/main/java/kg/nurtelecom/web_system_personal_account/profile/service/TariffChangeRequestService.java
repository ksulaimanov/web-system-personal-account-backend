package kg.nurtelecom.web_system_personal_account.profile.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthUserRepository;
import kg.nurtelecom.web_system_personal_account.job_processor.outbox.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TariffChangeRequestService {

    private static final String TARIFF_CHANGE_AGGREGATE_TYPE = "TARIFF_CHANGE";

    private final AuthUserRepository authUserRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
}