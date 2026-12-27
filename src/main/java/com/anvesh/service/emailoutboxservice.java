
package com.anvesh.service;

import com.anvesh.entity.emailoutbox;
import com.anvesh.repository.emailoutboxrepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class emailoutboxservice {

    private final emailoutboxrepo emailoutboxrepo;
    private final emailencryptionservice encryptionservice;

    public emailoutboxservice(
            emailoutboxrepo emailoutboxrepo,
            emailencryptionservice encryptionservice) {

        this.emailoutboxrepo = emailoutboxrepo;
        this.encryptionservice = encryptionservice;
    }

    @Transactional
    public void queueVerificationEmail(
            String recipientEmail,
            String rawToken) {

        emailoutboxrepo.deletePendingByRecipient(recipientEmail);

        emailoutbox email = new emailoutbox();

        email.setRecipientEmail(recipientEmail);
        email.setEncryptedPayload(
                encryptionservice.encrypt(rawToken)
        );
        email.setMessageType("EMAIL_VERIFICATION");
        email.setStatus("PENDING");
        email.setAttempts(0);
        email.setNextAttemptAt(LocalDateTime.now());

        emailoutboxrepo.save(email);
    }

    @Transactional
    public void queueTeacherInvitationEmail(
            String recipientEmail,
            String rawToken) {

        emailoutbox outbox = new emailoutbox();

        outbox.setRecipientEmail(recipientEmail);
        outbox.setEncryptedPayload(
                encryptionservice.encrypt(rawToken)
        );
        outbox.setMessageType("TEACHER_INVITATION");
        outbox.setStatus("PENDING");
        outbox.setAttempts(0);
        outbox.setNextAttemptAt(LocalDateTime.now());

        emailoutboxrepo.save(outbox);
    }

    @Transactional
    public void queueNotificationEmail(
            String recipientEmail,
            String subject,
            String body) {

        emailoutbox outbox = new emailoutbox();

        String payload = subject + "\n" + body;

        outbox.setRecipientEmail(recipientEmail);
        outbox.setEncryptedPayload(
                encryptionservice.encrypt(payload)
        );
        outbox.setMessageType("NOTIFICATION");
        outbox.setStatus("PENDING");
        outbox.setAttempts(0);
        outbox.setNextAttemptAt(LocalDateTime.now());

        emailoutboxrepo.save(outbox);
    }

    public long countRecentEmails(
            String recipientEmail,
            LocalDateTime since) {

        return emailoutboxrepo
                .countByRecipientEmailAndCreatedAtAfter(
                        recipientEmail, since);
    }
}
