package com.anvesh.dto;

import com.anvesh.entity.notification;
import java.time.LocalDateTime;

public class notificationresponse {

    private Long notificationId;
    private String notificationType;
    private String title;
    private String message;
    private String referenceType;
    private Long referenceId;
    private boolean read;
    private LocalDateTime createdAt;

    public notificationresponse(notification notification) {
        this.notificationId = notification.getNotificationId();
        this.notificationType = notification.getNotificationType();
        this.title = notification.getTitle();
        this.message = notification.getMessage();
        this.referenceType = notification.getReferenceType();
        this.referenceId = notification.getReferenceId();
        this.read = notification.isRead();
        this.createdAt = notification.getCreatedAt();
    }

    public Long getNotificationId() {
        return notificationId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}