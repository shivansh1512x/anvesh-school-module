package com.anvesh.controller;

import com.anvesh.dto.schoolaccountstatusresponse;
import com.anvesh.dto.schooldirectoryresponse;
import com.anvesh.dto.schoolregistrationrequest;
import com.anvesh.dto.schoolregistrationresponse;
import com.anvesh.service.schoolservice;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/schools")
public class schoolcontroller {
    private final schoolservice schoolservice;

    public schoolcontroller(schoolservice schoolservice) {
        this.schoolservice = schoolservice;
    }

    @PostMapping("/register")
    public ResponseEntity<schoolregistrationresponse> registerSchool(
            @Valid @RequestBody schoolregistrationrequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(schoolservice.registerSchool(request));
    }

    @GetMapping
    public List<schooldirectoryresponse> getAllSchools() {
        return schoolservice.getApprovedSchools();
    }

    @GetMapping("/{id}")
    public schooldirectoryresponse getSchoolById(@PathVariable Long id) {
        return schoolservice.getApprovedSchoolById(id);
    }

    @GetMapping("/me/status")
    public schoolaccountstatusresponse getMySchoolStatus(Authentication authentication) {
        return schoolservice.getMySchoolStatus(authentication.getName());
    }
}
