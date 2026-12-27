
package com.anvesh.service;

import com.anvesh.dto.platformadminsetuprequest;
import com.anvesh.entity.user;
import com.anvesh.repository.userrpo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@Service
public class platformadminsetupservice {

    private final userrpo userrpo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.platform-admin.setup-secret:}")
    private String setupSecret;

    public platformadminsetupservice(
            userrpo userrpo,
            PasswordEncoder passwordEncoder) {
        this.userrpo = userrpo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void createPlatformAdmin(
            platformadminsetuprequest request,
            String providedSecret) {

        if (setupSecret == null || setupSecret.isBlank()
                || providedSecret == null
                || !MessageDigest.isEqual(
                setupSecret.getBytes(StandardCharsets.UTF_8),
                providedSecret.getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalArgumentException("Invalid setup secret");
        }

        if (userrpo.existsByRole("PLATFORM_ADMIN")) {
            throw new IllegalStateException(
                    "Platform Admin setup has already been completed");
        }

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userrpo.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException(
                    "This email is already registered");
        }

        user admin = new user();
        admin.setFullName(request.getFullName().trim());
        admin.setEmail(email);
        admin.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        admin.setRole("PLATFORM_ADMIN");
        admin.setSchool(null);
        admin.setEnabled(true);
        admin.setEmailVerified(true);

        userrpo.save(admin);
    }
}
