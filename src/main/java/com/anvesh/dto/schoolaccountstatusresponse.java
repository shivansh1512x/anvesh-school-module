package com.anvesh.dto;

import com.anvesh.entity.school;

public class schoolaccountstatusresponse {
    private final Long schoolId;
    private final String schoolName;
    private final String status;

    public schoolaccountstatusresponse(school value) {
        this.schoolId = value.getSchoolId();
        this.schoolName = value.getSchoolName();
        this.status = value.getStatus() == null ? "APPROVED" : value.getStatus();
    }
    public Long getSchoolId() { return schoolId; }
    public String getSchoolName() { return schoolName; }
    public String getStatus() { return status; }
}
