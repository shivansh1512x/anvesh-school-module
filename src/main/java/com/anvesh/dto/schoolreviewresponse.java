package com.anvesh.dto;

import com.anvesh.entity.school;
import java.time.LocalDateTime;

public class schoolreviewresponse {
    private final Long schoolId;
    private final String schoolName;
    private final String address;
    private final String email;
    private final String phone;
    private final String schoolCode;
    private final String board;
    private final String status;
    private final LocalDateTime createdAt;

    public schoolreviewresponse(school value) {
        this.schoolId = value.getSchoolId();
        this.schoolName = value.getSchoolName();
        this.address = value.getAddress();
        this.email = value.getEmail();
        this.phone = value.getPhone();
        this.schoolCode = value.getSchoolCode();
        this.board = value.getBoard();
        this.status = value.getStatus();
        this.createdAt = value.getCreatedAt();
    }
    public Long getSchoolId() { return schoolId; }
    public String getSchoolName() { return schoolName; }
    public String getAddress() { return address; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getSchoolCode() { return schoolCode; }
    public String getBoard() { return board; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
