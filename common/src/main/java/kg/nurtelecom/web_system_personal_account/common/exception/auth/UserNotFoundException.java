package kg.nurtelecom.web_system_personal_account.common.exception.auth;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String phone) {
        super("User not found with phone: " + phone);
    }
}
