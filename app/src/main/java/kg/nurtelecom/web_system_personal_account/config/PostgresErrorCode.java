package kg.nurtelecom.web_system_personal_account.config;

import java.util.Arrays;
import java.util.Optional;

public enum PostgresErrorCode {
    AUTHENTICATION_FAILED("28P01"),
    DATABASE_NOT_FOUND("3D000"),
    CONNECTION_FAILURE("08006"),
    CONNECTION_REFUSED("08001");

    private final String code;

    PostgresErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Optional<PostgresErrorCode> fromCode(String code) {
        return Arrays.stream(values())
                .filter(e -> e.code.equals(code))
                .findFirst();
    }
}
