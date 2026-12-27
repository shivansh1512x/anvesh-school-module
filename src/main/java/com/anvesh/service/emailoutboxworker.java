
package com.anvesh.service;

import com.anvesh.entity.emailoutbox;
import com.anvesh.repository.emailoutboxrepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnProperty(
        prefix = "app.mail",
        name = "enabled",
        havingValue = "true"
)
public class emailoutboxworker {

    private static final Logger log =
            LoggerFactory.getLogger(emailoutboxworker.class);

    private static final int MAX_ATTEMPTS = 5;

    private final emailoutboxrepo outboxrepo;
    private final emailencryptionservice encryptionservice;
    private final emailservice emailservice;

    public emailoutboxworker(
            emailoutboxrepo outboxrepo,
            emailencryptionservice encryptionservice,
            emailservice emailservice) {

        this.outboxrepo = outboxrepo;
        this.encryptionservice = encryptionservice;
        this.emailservice = emailservice;
    }

    @Scheduled(fixedDelay = 30000)
    public void processPendingEmails() {

        List<emailoutbox> emails =
                outboxrepo
                        .findTop20ByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(
                                "PENDING",
                                LocalDateTime.now()
                        );

        for (emailoutbox email : emails) {

            int claimed = outboxrepo.claimEmail(email.getId());

            if (claimed == 1) {
                processEmail(email.getId());
            }
        }
    }

    @Scheduled(fixedDelay = 60000)
    public void recoverStuckEmails() {

        LocalDateTime cutoff =
                LocalDateTime.now().minusMinutes(15);

        int recovered = outboxrepo.recoverStuckEmails(cutoff);

        if (recovered > 0) {
            log.info("Recovered {} stuck email records", recovered);
        }
    }

    private void processEmail(Long emailId) {

        try {

            emailoutbox email = outboxrepo.findById(emailId)
                    .orElseThrow();

            if (!"PROCESSING".equals(email.getStatus())) {
                return;
            }

            String payload =
                    encryptionservice.decrypt(email.getEncryptedPayload());

            String messageType = email.getMessageType();

            if ("EMAIL_VERIFICATION".equals(messageType)
                    || "TEACHER_INVITATION".equals(messageType)) {

                emailservice.sendVerificationEmail(
                        email.getRecipientEmail(),
                        payload
                );

            } else if ("NOTIFICATION".equals(messageType)) {

                int separator = payload.indexOf('\n');

                if (separator <= 0) {
                    throw new IllegalArgumentException(
                            "Invalid notification email payload");
                }

                String subject = payload.substring(0, separator);
                String body = payload.substring(separator + 1);

                emailservice.sendNotificationEmail(
                        email.getRecipientEmail(),
                        subject,
                        body
                );

            } else {
                throw new IllegalArgumentException(
                        "Unsupported email message type: " + messageType);
            }

            outboxrepo.completeProcessing(
                    emailId,
                    "SENT",
                    email.getAttempts(),
                    email.getNextAttemptAt(),
                    LocalDateTime.now(),
                    null
            );

        } catch (Exception exception) {

            log.error(
                    "Email processing failed for outbox ID {}. Reason: {}",
                    emailId,
                    exception.getMessage(),
                    exception
            );

            handleFailure(emailId);
        }
    }

    private void handleFailure(Long emailId) {

        emailoutbox email = outboxrepo.findById(emailId)
                .orElse(null);

        if (email == null ||
                !"PROCESSING".equals(email.getStatus())) {
            return;
        }

        int attempts = email.getAttempts() + 1;

        if (attempts >= MAX_ATTEMPTS) {

            outboxrepo.completeProcessing(
                    emailId,
                    "FAILED",
                    attempts,
                    email.getNextAttemptAt(),
                    null,
                    "Maximum email delivery attempts reached"
            );

        } else {

            long delayMinutes =
                    Math.min(1L << attempts, 60L);

            LocalDateTime nextAttempt =
                    LocalDateTime.now().plusMinutes(delayMinutes);

            outboxrepo.completeProcessing(
                    emailId,
                    "PENDING",
                    attempts,
                    nextAttempt,
                    null,
                    "Email delivery attempt failed"
            );
        }
    }
}
