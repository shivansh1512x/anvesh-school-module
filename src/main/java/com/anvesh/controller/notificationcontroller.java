
package com.anvesh.controller;

import com.anvesh.dto.notificationresponse;
import com.anvesh.service.notificationservice;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class notificationcontroller {

    private final notificationservice notificationservice;

    public notificationcontroller(notificationservice notificationservice) {
        this.notificationservice = notificationservice;
    }

    private Long getCurrentUserId(Authentication authentication) {
        return notificationservice.getUserIdByEmail(
                authentication.getName());
    }

    @GetMapping
    public ResponseEntity<List<notificationresponse>> getMyNotifications(
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationservice.getMyNotifications(
                        getCurrentUserId(authentication)));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<notificationresponse>> getUnreadNotifications(
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationservice.getUnreadNotifications(
                        getCurrentUserId(authentication)));
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication) {

        return ResponseEntity.ok(
                notificationservice.getUnreadCount(
                        getCurrentUserId(authentication)));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {

        notificationservice.markAsRead(
                notificationId,
                getCurrentUserId(authentication));

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            Authentication authentication) {

        notificationservice.markAllAsRead(
                getCurrentUserId(authentication));

        return ResponseEntity.noContent().build();
    }
}
