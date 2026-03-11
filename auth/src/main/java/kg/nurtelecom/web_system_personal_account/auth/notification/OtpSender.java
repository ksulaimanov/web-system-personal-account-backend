package kg.nurtelecom.web_system_personal_account.auth.notification;

import java.util.Map;

public interface OtpSender {

    NotificationChannel getChannel();

    SendResult sendOtp(String destination, String otp, Map<String, Object> meta);
}