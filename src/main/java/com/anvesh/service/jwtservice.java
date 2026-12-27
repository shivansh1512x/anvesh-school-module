package com.anvesh.service;

import com.anvesh.entity.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class jwtservice {

    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.expiration-ms:900000}")
    private long expirationMs;

    public jwtservice(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String generateToken(user existingUser) {

        Instant now = Instant.now();

        List<String> roles = List.of(
                "ROLE_" + existingUser.getRole()
        );

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ANVESH")
                .issuedAt(now)
                .expiresAt(now.plusMillis(expirationMs))
                .subject(existingUser.getEmail())
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}