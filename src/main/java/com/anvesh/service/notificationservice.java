
package com.anvesh.service;

import com.anvesh.dto.notificationresponse;
import com.anvesh.entity.notification;
import com.anvesh.entity.user;
import com.anvesh.repository.notificationrepo;
import com.anvesh.repository.userrpo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class notificationservice {

    private final notificationrepo notificationrepo;
    private final userrpo userrpo;
    private final emailoutboxservice emailoutboxservice;

    public notificationservice(
            notificationrepo notificationrepo,
            userrpo userrpo,
            emailoutboxservice emailoutboxservice) {

        this.notificationrepo = notificationrepo;
        this.userrpo = userrpo;
        this.emailoutboxservice = emailoutboxservice;
    }

    public Long getUserIdByEmail(String email) {
        return userrpo.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"))
                .getUserId();
    }

    public List<notificationresponse> getMyNotifications(Long userId) {
        return notificationrepo
                .findAllByRecipient_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationresponse::new)
                .toList();
    }

    public List<notificationresponse> getUnreadNotifications(Long userId) {
        return notificationrepo
                .findAllByRecipient_UserIdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationresponse::new)
                .toList();
    }

    public long getUnreadCount(Long userId) {
        return notificationrepo.countByRecipient_UserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        notification existing = notificationrepo.findById(notificationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Notification not found"));

        if (!existing.getRecipient().getUserId().equals(userId)) {
            throw new IllegalArgumentException(
                    "Notification does not belong to this user");
        }

        existing.setRead(true);
        notificationrepo.save(existing);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<notification> notifications =
                notificationrepo
                        .findAllByRecipient_UserIdAndReadFalseOrderByCreatedAtDesc(userId);

        for (notification existing : notifications) {
            existing.setRead(true);
        }

        notificationrepo.saveAll(notifications);
    }

    @Transactional
    public void createNotification(
            Long userId,
            String type,
            String title,
            String message,
            String referenceType,
            Long referenceId) {

        user recipient = userrpo.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        notification newNotification = new notification();
        newNotification.setRecipient(recipient);
        newNotification.setNotificationType(type);
        newNotification.setTitle(title);
        newNotification.setMessage(message);
        newNotification.setReferenceType(referenceType);
        newNotification.setReferenceId(referenceId);

        notificationrepo.save(newNotification);

        emailoutboxservice.queueNotificationEmail(
                recipient.getEmail(),
                title,
                message
        );
    }
}
