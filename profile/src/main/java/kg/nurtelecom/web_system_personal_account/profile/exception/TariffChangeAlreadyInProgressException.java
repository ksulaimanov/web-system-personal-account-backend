package kg.nurtelecom.web_system_personal_account.profile.exception;

public class TariffChangeAlreadyInProgressException extends RuntimeException {

    public static final String DEFAULT_MESSAGE = "Операция смены тарифа уже выполняется";

    public TariffChangeAlreadyInProgressException() {
        super(DEFAULT_MESSAGE);
    }

    public TariffChangeAlreadyInProgressException(Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
    }
}
