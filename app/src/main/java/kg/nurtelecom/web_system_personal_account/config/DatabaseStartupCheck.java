package kg.nurtelecom.web_system_personal_account.config;


import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseStartupCheck {

    private final DataSource dataSource;
    private static final Logger log = LoggerFactory.getLogger(DatabaseStartupCheck.class);

    public DatabaseStartupCheck(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @PostConstruct
    public void checkConnection() {
        try (Connection connection = dataSource.getConnection()) {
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
