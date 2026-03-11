package kg.nurtelecom.web_system_personal_account.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
@Log4j2
@RequiredArgsConstructor
public class DatabaseStartupCheck {

    private final DataSource dataSource;

    @PostConstruct
    public void initialize() {
        try (Connection currentConnection = dataSource.getConnection()) {
            log.info("Database connection established successfully");

        } catch (SQLException ex) {
            String sqlState = ex.getSQLState();

            PostgresErrorCode.fromCode(sqlState).ifPresentOrElse(
                    error -> handleKnownError(error, ex),
                    () -> log.error("Unexpected database error. SQLState={}", sqlState, ex)
            );

            throw new IllegalStateException("Database connection check failed", ex);
        }
    }

    private void handleKnownError(PostgresErrorCode error, SQLException ex) {
        switch (error) {
            case AUTHENTICATION_FAILED ->
                    log.error("Database authentication failed (invalid username or password)", ex);

            case DATABASE_NOT_FOUND ->
                    log.error("Database does not exist", ex);

            case CONNECTION_FAILURE, CONNECTION_REFUSED ->
                    log.error("Database connection failed (connection refused / timeout)", ex);
        }
    }
}

