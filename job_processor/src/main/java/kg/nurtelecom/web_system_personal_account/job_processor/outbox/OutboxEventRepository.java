package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    @Query(value = """
        SELECT * FROM events_outbox
        WHERE status = 'PENDING'
          AND (next_retry_at IS NULL OR next_retry_at <= now())
          AND (locked_until  IS NULL OR locked_until  <= now())
        ORDER BY created_at ASC
        LIMIT :batchSize
        """, nativeQuery = true)
    List<OutboxEvent> findEligible(@Param("batchSize") int batchSize);

    @Modifying
    @Query(value = """
        UPDATE events_outbox
        SET locked_until = :lockedUntil
        WHERE event_id = :eventId
          AND status = 'PENDING'
          AND (next_retry_at IS NULL OR next_retry_at <= now())
          AND (locked_until  IS NULL OR locked_until  <= now())
        """, nativeQuery = true)
    int claim(@Param("eventId") UUID eventId,
              @Param("lockedUntil") OffsetDateTime lockedUntil);
    @Modifying
    @Query(value = """
        UPDATE events_outbox
        SET status       = 'SUCCEEDED',
            published_at = now(),
            locked_until = NULL,
            last_error   = NULL
        WHERE event_id = :eventId
        """, nativeQuery = true)
    void markSucceeded(@Param("eventId") UUID eventId);

    @Modifying
    @Query(value = """
        UPDATE events_outbox
        SET attempt_count = attempt_count + 1,
            next_retry_at = :nextRetryAt,
            last_error    = :lastError,
            locked_until  = NULL
        WHERE event_id = :eventId
        """, nativeQuery = true)
    void markRetryableError(@Param("eventId") UUID eventId,
                            @Param("nextRetryAt") OffsetDateTime nextRetryAt,
                            @Param("lastError") String lastError);

    @Modifying
    @Query(value = """
        UPDATE events_outbox
        SET status       = 'FAILED',
            last_error   = :lastError,
            locked_until = NULL
        WHERE event_id = :eventId
        """, nativeQuery = true)
    void markFailed(@Param("eventId") UUID eventId,
                    @Param("lastError") String lastError);

    Optional<OutboxEvent> findTopByAggregateIdAndAggregateTypeOrderByCreatedAtDesc(
            UUID aggregateId, String aggregateType);
}