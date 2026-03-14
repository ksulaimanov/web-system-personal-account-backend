package kg.nurtelecom.web_system_personal_account.auth.notification;

import java.util.Map;

public interface NotificationService {

    void sendOtp(String phone, String channel, String code);

    SendResult sendOtp(
            String channel,
            String destination,
            String otp,
            Map<String, Object> meta
    );
}