
package com.anvesh.controller;

import com.anvesh.dto.platformadminsetuprequest;
import com.anvesh.service.platformadminsetupservice;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class platformadminsetupcontroller {

    private final platformadminsetupservice setupservice;

    public platformadminsetupcontroller(
            platformadminsetupservice setupservice) {
        this.setupservice = setupservice;
    }

    @PostMapping("/platform-admin/setup")
    public ResponseEntity<String> setupPlatformAdmin(
            @Valid @RequestBody platformadminsetuprequest request,
            @RequestHeader("X-Platform-Setup-Secret") String secret) {

        setupservice.createPlatformAdmin(request, secret);

        return ResponseEntity.ok(
                "Platform Admin created successfully");
    }
}
