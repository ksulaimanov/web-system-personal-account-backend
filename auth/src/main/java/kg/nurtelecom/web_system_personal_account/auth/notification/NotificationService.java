package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;

public interface NotificationService {
    AuthChannel getChannel();

    void sendOtp(String destination, String code);
}