
package com.anvesh.service;

import com.anvesh.repository.teacherinvitationtokenrepo;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class teacherinvitationcleanup {

    private final teacherinvitationtokenrepo tokenrepo;

    public teacherinvitationcleanup(
            teacherinvitationtokenrepo tokenrepo) {
        this.tokenrepo = tokenrepo;
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupExpiredInvitations() {
        tokenrepo.deleteExpiredTokens(LocalDateTime.now());
    }
}
