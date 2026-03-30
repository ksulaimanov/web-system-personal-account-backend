package kg.nurtelecom.web_system_personal_account.auth.service;

import java.util.Map;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthSecurityEventEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthEventType;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthMethod;
import kg.nurtelecom.web_system_personal_account.auth.payload.ClientInfo;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthSecurityEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthSecurityEventService {

    private final AuthSecurityEventRepository repository;

    public void logEvent(
            AuthUserEntity userEntity,
            AuthEventType authEventType,
            AuthMethod authMethod,
            boolean success,
            String failReason,
            ClientInfo clientInfo,
            Map<String, Object> meta
    ) {

        AuthSecurityEventEntity event = new AuthSecurityEventEntity();

        event.setUser(userEntity);
        event.setEventType(authEventType);
        event.setAuthMethod(authMethod);
        event.setSuccess(success);
        event.setFailReason(failReason);
        event.setIpAddress(clientInfo.ip());
        event.setUserAgent(clientInfo.userAgent());

        event.setMeta(meta);

        repository.save(event);
    }
}
