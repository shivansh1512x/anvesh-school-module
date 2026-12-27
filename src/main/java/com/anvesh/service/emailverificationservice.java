
package com.anvesh.service;

import com.anvesh.entity.emailverificationtoken;
import com.anvesh.entity.user;
import com.anvesh.repository.emailverificationtokenrepo;
import com.anvesh.repository.userrpo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;

@Service
public class emailverificationservice {

    private final emailverificationtokenrepo tokenrepo;
    private final userrpo userrpo;
    private final emailoutboxservice outboxservice;
    private final SecureRandom secureRandom = new SecureRandom();
    private final notificationservice notificationservice;

    public emailverificationservice(
            emailverificationtokenrepo tokenrepo,
            userrpo userrpo,
            emailoutboxservice outboxservice,
            notificationservice notificationservice) {

        this.tokenrepo = tokenrepo;
        this.userrpo = userrpo;
        this.outboxservice = outboxservice;
        this.notificationservice = notificationservice;
    }

    @Transactional
    public String generateToken(user existingUser) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        tokenrepo.deleteByUser_UserId(existingUser.getUserId());
        tokenrepo.flush();

        emailverificationtoken token =
                new emailverificationtoken();

        token.setUser(existingUser);
        token.setTokenHash(tokenHash);
        token.setCreatedAt(LocalDateTime.now());
        token.setExpiresAt(LocalDateTime.now().plusHours(24));

        tokenrepo.save(token);

        return rawToken;
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid verification token");
        }

        String tokenHash = hashToken(rawToken);

        emailverificationtoken token = tokenrepo
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or expired verification token"));

        if (!token.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Invalid or expired verification token");
        }

        user existingUser = token.getUser();
        existingUser.setEmailVerified(true);
        userrpo.save(existingUser);

        if ("TEACHER".equals(existingUser.getRole())
                && existingUser.getSchool() != null) {

            user schoolAdmin = userrpo
                    .findAllBySchool_SchoolIdAndRole(
                            existingUser.getSchool().getSchoolId(),
                            "SCHOOL_ADMIN")
                    .stream()
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "School Admin not found"));

            notificationservice.createNotification(
                    schoolAdmin.getUserId(),
                    "TEACHER_VERIFIED",
                    "Teacher Email Verified",
                    existingUser.getFullName()
                            + " has successfully verified their email.",
                    "USER",
                    existingUser.getUserId()
            );
        }

        tokenrepo.delete(token);
    }

    @Transactional
    public void resendVerification(String email) {

        if (email == null || email.isBlank()) {
            return;
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        user existingUser = userrpo.findByEmail(normalizedEmail)
                .orElse(null);

        if (existingUser == null || existingUser.isEmailVerified()) {
            return;
        }

        LocalDateTime limit =
                LocalDateTime.now().minusMinutes(15);

        if (outboxservice.countRecentEmails(normalizedEmail, limit) >= 3) {
            return;
        }

        String rawToken = generateToken(existingUser);

        outboxservice.queueVerificationEmail(
                normalizedEmail,
                rawToken
        );
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8));

            return java.util.HexFormat.of().formatHex(hash);

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to generate token hash", ex);
        }
    }
}
