package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class NoOpNotificationService implements NotificationService {

    @Override
    public void sendOtp(String phone, AuthChannel channel, String code) {
    }
}