package com.anvesh.dto;

import com.anvesh.entity.studentjoinrequest;
import java.time.LocalDateTime;

public class studentjoinrequestresponse {
    private final Long requestId;
    private final Long userId;
    private final String studentName;
    private final String studentEmail;
    private final Long schoolId;
    private final String schoolName;
    private final String status;
    private final LocalDateTime requestedAt;
    private final LocalDateTime reviewedAt;

    public studentjoinrequestresponse(studentjoinrequest request) {
        this.requestId = request.getRequestId();
        this.userId = request.getRequester().getUserId();
        this.studentName = request.getRequester().getFullName();
        this.studentEmail = request.getRequester().getEmail();
        this.schoolId = request.getSchool().getSchoolId();
        this.schoolName = request.getSchool().getSchoolName();
        this.status = request.getStatus();
        this.requestedAt = request.getRequestedAt();
        this.reviewedAt = request.getReviewedAt();
    }
    public Long getRequestId() { return requestId; }
    public Long getUserId() { return userId; }
    public String getStudentName() { return studentName; }
    public String getStudentEmail() { return studentEmail; }
    public Long getSchoolId() { return schoolId; }
    public String getSchoolName() { return schoolName; }
    public String getStatus() { return status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
}
