package com.anvesh.repository;

import com.anvesh.entity.emailverificationtoken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface emailverificationtokenrepo
        extends JpaRepository<emailverificationtoken, Long> {

    Optional<emailverificationtoken> findByTokenHash(String tokenHash);

    Optional<emailverificationtoken> findByUser_UserId(Long userId);

    void deleteByUser_UserId(Long userId);
}