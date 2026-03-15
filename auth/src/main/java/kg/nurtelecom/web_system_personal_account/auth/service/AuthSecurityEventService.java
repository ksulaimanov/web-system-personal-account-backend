package kg.nurtelecom.web_system_personal_account.auth.service;

import kg.nurtelecom.web_system_personal_account.auth.entity.AuthSecurityEventEntity;
import kg.nurtelecom.web_system_personal_account.auth.entity.AuthUserEntity;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthEventType;
import kg.nurtelecom.web_system_personal_account.auth.enums.AuthMethod;
import kg.nurtelecom.web_system_personal_account.auth.repository.AuthSecurityEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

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
        String ip,
        String userAgent
        ) {

        AuthSecurityEventEntity event = new AuthSecurityEventEntity();

        event.setUser(userEntity);
        event.setEventType(authEventType);
        event.setAuthMethod(authMethod);
        event.setSuccess(success);
        event.setFailReason(failReason);
        event.setMeta(Map.of(
                "ip", ip,
                "userAgent", userAgent
        ));        event.setIpAddress(ip);
        event.setUserAgent(userAgent);

        repository.save(event);
    }
}
