package kg.nurtelecom.web_system_personal_account.job_processor.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TariffChangeProfileRepository extends JpaRepository<OutboxEvent, UUID> {

    @Query("""
            select e
            from OutboxEvent e
            where e.aggregateId = :userId
              and e.eventType = :eventType
              and e.status in :statuses
            order by e.createdAt desc
            """)
    Optional<OutboxEvent> findLatestByUserAndStatuses(@Param("userId") UUID userId,
                                                      @Param("eventType") String eventType,
                                                      @Param("statuses") List<OutboxStatus> statuses);
}
