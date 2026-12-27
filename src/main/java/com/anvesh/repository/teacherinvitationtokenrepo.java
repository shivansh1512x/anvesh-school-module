
package com.anvesh.repository;

import com.anvesh.entity.teacherinvitationtoken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

import java.util.Optional;

public interface teacherinvitationtokenrepo
        extends JpaRepository<teacherinvitationtoken, Long> {

    Optional<teacherinvitationtoken> findByTokenHash(String tokenHash);

    Optional<teacherinvitationtoken> findByUser_UserId(Long userId);

    void deleteByUser_UserId(Long userId);

    @Modifying
    @Transactional
    @Query("""
    DELETE FROM teacherinvitationtoken t
    WHERE t.expiresAt <= :now
    """)
    int deleteExpiredTokens(@Param("now") LocalDateTime now);

}
