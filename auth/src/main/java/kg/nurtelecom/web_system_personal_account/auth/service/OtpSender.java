package kg.nurtelecom.web_system_personal_account.auth.service;

public interface OtpSender {
    void sendOtp(String phone, String channel, String code);
}
