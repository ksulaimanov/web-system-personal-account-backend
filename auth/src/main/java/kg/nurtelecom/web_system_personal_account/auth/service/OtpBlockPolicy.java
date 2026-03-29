package kg.nurtelecom.web_system_personal_account.auth.service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import kg.nurtelecom.web_system_personal_account.auth.config.OtpBlockProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;



@Service
@RequiredArgsConstructor
public class OtpBlockPolicy {

    private final OtpBlockProperties otpBlockProperties;

    public Duration resolveBlockDuration(int attempts) {
        return Optional.ofNullable(otpBlockProperties.getRules())
                .orElse(List.of())
                .stream()
                .filter(rule -> attempts >= rule.getAttempts())
                .map(OtpBlockProperties.BlockRule::getDuration)
                .max(Duration::compareTo)
                .orElse(Duration.ZERO);

    }
}
