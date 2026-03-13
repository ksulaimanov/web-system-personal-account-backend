package kg.nurtelecom.web_system_personal_account.auth.notification;

public interface NotificationService {
    void sendOtp(String phone, String channel, String code);
}
