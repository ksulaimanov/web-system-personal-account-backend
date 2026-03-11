package kg.nurtelecom.web_system_personal_account.config;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
public enum PostgresErrorCode {
    AUTHENTICATION_FAILED("28P01"),
    DATABASE_NOT_FOUND("3D000"),
    CONNECTION_FAILURE("08006"),
    CONNECTION_REFUSED("08001");

    private final String code;

    PostgresErrorCode(String code) {
        this.code = code;
    }

    public static Optional<PostgresErrorCode> fromCode(String currentCode) {
        return Arrays.stream(values())
                .filter(error -> error.code.equals(currentCode))
                .findFirst();
    }
}
