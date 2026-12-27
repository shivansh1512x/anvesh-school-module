package com.anvesh.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@ConditionalOnProperty(
        prefix = "app.mail",
        name = "enabled",
        havingValue = "true"
)
public class emailverificationlistener {

    private final emailservice emailservice;

    public emailverificationlistener(emailservice emailservice) {
        this.emailservice = emailservice;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEmailVerification(emailverificationevent event) {

        emailservice.sendVerificationEmail(
                event.getRecipientEmail(),
                event.getRawToken()
        );
    }
}