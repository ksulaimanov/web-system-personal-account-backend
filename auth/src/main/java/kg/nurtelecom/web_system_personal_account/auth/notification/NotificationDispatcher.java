package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationDispatcher {

    private final List<NotificationService> services;

    public void sendOtp(String destination, AuthChannel channel, String code) {
        for (NotificationService service : services) {
            service.sendOtp(destination, channel, code);
        }
    }
}
