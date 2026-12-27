
package com.anvesh.controller;

import com.anvesh.dto.teacherpasswordchangeRequest;
import com.anvesh.dto.teacherrequest;
import com.anvesh.dto.teacherresponse;
import com.anvesh.dto.teacherpasswordrequest;
import com.anvesh.service.teacherservice;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
public class teachercontroller {

    private final teacherservice teacherservice;

    public teachercontroller(teacherservice teacherservice) {
        this.teacherservice = teacherservice;
    }


    @PostMapping("/{teacherId}/resend-invitation")
    public ResponseEntity<teacherresponse> resendInvitation(
            Authentication authentication,
            @PathVariable Long teacherId) {

        return ResponseEntity.ok(
                teacherservice.resendTeacherInvitation(
                        authentication.getName(), teacherId));
    }


    @DeleteMapping("/{teacherId}/invitation")
    public ResponseEntity<Map<String, String>> cancelInvitation(
            Authentication authentication,
            @PathVariable Long teacherId) {

        teacherservice.cancelTeacherInvitation(
                authentication.getName(), teacherId);

        return ResponseEntity.ok(Map.of(
                "message", "Teacher invitation cancelled successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<teacherresponse> getMyProfile(
            Authentication authentication) {

        return ResponseEntity.ok(
                teacherservice.getMyTeacherProfile(
                        authentication.getName()));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(
            Authentication authentication,
            @Valid @RequestBody teacherpasswordchangeRequest request) {

        teacherservice.changeTeacherPassword(
                authentication.getName(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Password changed successfully"));
    }

    @PostMapping
    public ResponseEntity<teacherresponse> inviteTeacher(
            Authentication authentication,
            @Valid @RequestBody teacherrequest request) {

        teacherresponse response = teacherservice.inviteTeacher(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<teacherresponse>> getTeachers(
            Authentication authentication) {

        return ResponseEntity.ok(
                teacherservice.getTeachers(authentication.getName()));
    }

    @GetMapping("/{teacherId}")
    public ResponseEntity<teacherresponse> getTeacher(
            Authentication authentication,
            @PathVariable Long teacherId) {

        return ResponseEntity.ok(
                teacherservice.getTeacher(authentication.getName(), teacherId));
    }

    @PutMapping("/{teacherId}")
    public ResponseEntity<teacherresponse> updateTeacher(
            Authentication authentication,
            @PathVariable Long teacherId,
            @Valid @RequestBody teacherrequest request) {

        return ResponseEntity.ok(
                teacherservice.updateTeacher(
                        authentication.getName(), teacherId, request));
    }

    @PatchMapping("/{teacherId}/deactivate")
    public ResponseEntity<teacherresponse> deactivateTeacher(
            Authentication authentication,
            @PathVariable Long teacherId) {

        return ResponseEntity.ok(
                teacherservice.setTeacherEnabled(
                        authentication.getName(), teacherId, false));
    }

    @PatchMapping("/{teacherId}/activate")
    public ResponseEntity<teacherresponse> activateTeacher(
            Authentication authentication,
            @PathVariable Long teacherId) {

        return ResponseEntity.ok(
                teacherservice.setTeacherEnabled(
                        authentication.getName(), teacherId, true));
    }

    @PostMapping("/setup-password")
    public ResponseEntity<Map<String, String>> setupPassword(
            @Valid @RequestBody teacherpasswordrequest request) {

        teacherservice.setupTeacherPassword(request);

        return ResponseEntity.ok(Map.of(
                "message", "Password set successfully. Verify your email before login."));
    }
}
