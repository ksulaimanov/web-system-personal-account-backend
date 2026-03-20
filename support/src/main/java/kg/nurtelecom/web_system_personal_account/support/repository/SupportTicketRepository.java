package kg.nurtelecom.web_system_personal_account.support.repository;

import kg.nurtelecom.web_system_personal_account.support.entity.SupportTicket;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SupportTicketRepository  extends JpaRepository<SupportTicket, UUID> {

    @Modifying
    @Query("""
        update SupportTicket t
           set t.jiraIssueKey = :jiraIssueKey
         where t.ticketId = :ticketId
           and t.jiraIssueKey is null
    """)
    int setJiraIssueKeyIfAbsent(@Param("ticketId") UUID ticketId,
                                @Param("jiraIssueKey") String jiraIssueKey);

    @Query("""
            select t from SupportTicket t 
            where t.userId = :userId 
            and t.status in :statuses 
            order by t.createdAt desc
            """)
    List<SupportTicket> findOpenByUserId(@Param("userId") UUID userId,
                                         @Param("statuses") List<String> statuses,
                                         Pageable pageable);


    List<SupportTicket> findByUserIdAndStatusInOrderByCreatedAtDesc(
            UUID userId,
            Collection<String> statuses,
            Pageable pageable
    );
}
