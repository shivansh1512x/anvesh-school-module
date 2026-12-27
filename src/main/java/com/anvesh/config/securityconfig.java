package com.anvesh.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import java.util.Collection;
import java.util.List;
import java.util.Base64;

@Configuration
public class securityconfig {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecretKey secretKey() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must contain at least 32 bytes");
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<SecurityContext>(secretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("ANVESH"));
        return decoder;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            List<String> roles = jwt.getClaimAsStringList("roles");

            if (roles == null) {
                return List.of();
            }

            return roles.stream()
                    .map(role ->
                            (GrantedAuthority)
                                    new SimpleGrantedAuthority(role))
                    .toList();
        });

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter converter) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/platform-admin/**").hasRole("PLATFORM_ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/student/school-join-requests")
                        .hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/student/school-join-requests/me")
                        .hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/school-admin/student-join-requests/**")
                        .hasRole("SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/school-admin/student-join-requests/**")
                        .hasRole("SCHOOL_ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/schools/register"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/teachers/setup-password"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/teachers/me"
                        ).hasRole("TEACHER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/teachers/me/password"
                        ).hasRole("TEACHER")

                        .requestMatchers("/api/teachers/**")
                        .hasRole("SCHOOL_ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/opportunities/admin", "/api/opportunities/admin/**")
                        .hasRole("PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/opportunities/*/documents")
                        .hasRole("PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/opportunities/*/documents/**")
                        .hasRole("PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/opportunities/**").hasRole("PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/opportunities/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/opportunities/**").hasRole("PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/opportunities/**").hasRole("PLATFORM_ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/opportunities/**")
                        .hasRole("PLATFORM_ADMIN")


                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(converter)
                        )
                )

                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }
}