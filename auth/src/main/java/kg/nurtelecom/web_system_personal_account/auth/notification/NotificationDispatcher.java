package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NotificationDispatcher {

    private final Map<AuthChannel, NotificationService> serviceMap;

    public NotificationDispatcher(List<NotificationService> services) {
        this.serviceMap = services.stream()
                .collect(Collectors.toMap(
                        NotificationService::getChannel,
                        Function.identity()
                ));
    }

    public void sendOtp(String destination, AuthChannel channel, String code) {
        NotificationService service = serviceMap.get(channel);

        if (service == null) {
            throw new IllegalArgumentException("Unsupported channel: " + channel);
        }

        service.sendOtp(destination, code);
    }
}
