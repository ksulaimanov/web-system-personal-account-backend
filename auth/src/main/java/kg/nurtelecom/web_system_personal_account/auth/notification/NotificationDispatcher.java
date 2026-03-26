package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationDispatcher {

    private final Map<AuthChannel, NotificationService> serviceMap;

    public NotificationDispatcher(List<NotificationService> services) {
        this.serviceMap = new HashMap<>();

        for (NotificationService service : services) {
            NotificationService existingService = serviceMap.putIfAbsent(
                    service.getChannel(),
                    service
            );

            if (existingService != null) {
                throw new IllegalStateException("Duplicate notification service for channel: " + service.getChannel());
            }
        }
    }

    public void sendOtp(String destination, AuthChannel channel, String code) {
        NotificationService service = serviceMap.get(channel);

        if (service == null) {
            throw new IllegalArgumentException("Unsupported channel: " + channel);
        }

        service.sendOtp(destination, code);
    }
}
