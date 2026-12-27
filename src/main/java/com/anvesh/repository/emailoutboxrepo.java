
package com.anvesh.repository;

import com.anvesh.entity.emailoutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface emailoutboxrepo extends JpaRepository<emailoutbox, Long> {

    List<emailoutbox> findTop20ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
            String status,
            LocalDateTime currentTime
    );

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE email_outbox
        SET status = 'PROCESSING',
            processing_started_at = CURRENT_TIMESTAMP
        WHERE id = :id
          AND status = 'PENDING'
          AND next_attempt_at <= CURRENT_TIMESTAMP
        """, nativeQuery = true)
    int claimEmail(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE email_outbox
        SET status = 'PENDING',
            processing_started_at = NULL,
            next_attempt_at = CURRENT_TIMESTAMP
        WHERE status = 'PROCESSING'
          AND processing_started_at < :cutoff
        """, nativeQuery = true)
    int recoverStuckEmails(@Param("cutoff") LocalDateTime cutoff);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE email_outbox
        SET status = :status,
            attempts = :attempts,
            next_attempt_at = :nextAttemptAt,
            sent_at = :sentAt,
            last_error = :lastError,
            processing_started_at = NULL
        WHERE id = :id
          AND status = 'PROCESSING'
        """, nativeQuery = true)
    int completeProcessing(
            @Param("id") Long id,
            @Param("status") String status,
            @Param("attempts") int attempts,
            @Param("nextAttemptAt") LocalDateTime nextAttemptAt,
            @Param("sentAt") LocalDateTime sentAt,
            @Param("lastError") String lastError
    );

    long countByRecipientEmailAndCreatedAtAfter(
            String recipientEmail,
            LocalDateTime createdAt
    );

    @Modifying
    @Transactional
    @Query("""
    DELETE FROM emailoutbox e
    WHERE e.recipientEmail = :email
      AND e.status = 'PENDING'
    """)
    int deletePendingByRecipient(
            @Param("email") String email
    );

}
