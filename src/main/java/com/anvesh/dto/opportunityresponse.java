package com.anvesh.dto;

import java.time.LocalDateTime;

public class opportunityresponse {

    private Long opportunityId;
    private String title;
    private String description;
    private String category;
    private LocalDateTime applicationDeadline;
    private LocalDateTime createdAt;
    private String status;

    public opportunityresponse(Long opportunityId, String title,
                               String description, String category,
                               LocalDateTime applicationDeadline,
                               LocalDateTime createdAt, String status) {

        this.opportunityId = opportunityId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.applicationDeadline = applicationDeadline;
        this.createdAt = createdAt;
        this.status = status;
    }

    public Long getOpportunityId() {
        return opportunityId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getApplicationDeadline() {
        return applicationDeadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getStatus() {
        return status;
    }
}