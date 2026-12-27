package com.anvesh.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_join_requests", indexes = {
        @Index(name = "idx_student_join_school_status", columnList = "school_id, status"),
        @Index(name = "idx_student_join_user_status", columnList = "user_id, status")
})
public class studentjoinrequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private user requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private school school;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(nullable = false)
    private LocalDateTime requestedAt = LocalDateTime.now();

    private LocalDateTime reviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_user_id")
    private user reviewedBy;

    public Long getRequestId() { return requestId; }
    public user getRequester() { return requester; }
    public void setRequester(user requester) { this.requester = requester; }
    public school getSchool() { return school; }
    public void setSchool(school school) { this.school = school; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public user getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(user reviewedBy) { this.reviewedBy = reviewedBy; }
}
