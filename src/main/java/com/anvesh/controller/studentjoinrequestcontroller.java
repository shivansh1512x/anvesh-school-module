package com.anvesh.controller;

import com.anvesh.dto.studentjoinrequestcreate;
import com.anvesh.dto.studentjoinrequestreview;
import com.anvesh.dto.studentjoinrequestresponse;
import com.anvesh.service.studentjoinrequestservice;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
public class studentjoinrequestcontroller {
    private final studentjoinrequestservice service;
    public studentjoinrequestcontroller(studentjoinrequestservice service) { this.service = service; }

    @PostMapping("/api/student/school-join-requests")
    public ResponseEntity<studentjoinrequestresponse> submit(
            @Valid @RequestBody studentjoinrequestcreate request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submitRequest(auth.getName(), request.getSchoolCode()));
    }

    @GetMapping("/api/student/school-join-requests/me")
    public List<studentjoinrequestresponse> mine(Authentication auth) {
        return service.getMyRequests(auth.getName());
    }

    @GetMapping("/api/school-admin/student-join-requests/school-code")
    public Map<String, String> schoolCode(Authentication auth) {
        return Map.of("schoolCode", service.getSchoolCode(auth.getName()));
    }

    @GetMapping("/api/school-admin/student-join-requests")
    public List<studentjoinrequestresponse> pending(Authentication auth) {
        return service.getPendingForSchoolAdmin(auth.getName());
    }

    @GetMapping("/api/school-admin/student-join-requests/history")
    public List<studentjoinrequestresponse> history(Authentication auth) {
        return service.getRequestHistoryForSchoolAdmin(auth.getName());
    }

    @PatchMapping("/api/school-admin/student-join-requests/{requestId}/review")
    public studentjoinrequestresponse review(@PathVariable Long requestId,
            @Valid @RequestBody studentjoinrequestreview request, Authentication auth) {
        return service.reviewRequest(auth.getName(), requestId, request.getApprove());
    }
}
