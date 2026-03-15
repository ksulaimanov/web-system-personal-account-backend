package kg.nurtelecom.web_system_personal_account.auth.notification;

import kg.nurtelecom.web_system_personal_account.auth.enums.AuthChannel;

public interface NotificationService {
    void sendOtp(String destination, AuthChannel channel, String code);
}