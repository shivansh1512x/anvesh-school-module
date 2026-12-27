
package com.anvesh.controller;

import com.anvesh.dto.verifyemailrequest;
import com.anvesh.dto.resendverificationrequest;
import com.anvesh.service.emailverificationservice;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class emailverificationcontroller {

    private final emailverificationservice verificationservice;

    public emailverificationcontroller(
            emailverificationservice verificationservice) {

        this.verificationservice = verificationservice;
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @Valid @RequestBody verifyemailrequest request) {

        verificationservice.verifyEmail(request.getToken());

        return ResponseEntity.ok(
                Map.of("message", "Email verified successfully")
        );
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Map<String, String>> resendVerification(
            @Valid @RequestBody resendverificationrequest request) {

        verificationservice.resendVerification(request.getEmail());

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "If the account requires verification, instructions will be sent."
                )
        );
    }
}
