package com.anvesh.controller;

import com.anvesh.dto.schoolreviewresponse;
import com.anvesh.service.schoolservice;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/platform-admin/schools")
public class platformadminschoolcontroller {
    private final schoolservice schoolservice;

    public platformadminschoolcontroller(schoolservice schoolservice) {
        this.schoolservice = schoolservice;
    }

    @GetMapping("/pending")
    public List<schoolreviewresponse> getPendingSchools() {
        return schoolservice.getPendingSchoolRegistrations();
    }

    @GetMapping
    public List<schoolreviewresponse> getAllSchools() {
        return schoolservice.getAllSchoolRegistrations();
    }

    @PatchMapping("/{schoolId}/approve")
    public schoolreviewresponse approveSchool(@PathVariable Long schoolId) {
        return schoolservice.approveSchool(schoolId);
    }

    @PatchMapping("/{schoolId}/reject")
    public schoolreviewresponse rejectSchool(@PathVariable Long schoolId) {
        return schoolservice.rejectSchool(schoolId);
    }
}
