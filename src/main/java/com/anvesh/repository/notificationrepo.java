package com.anvesh.repository;

import com.anvesh.entity.notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface notificationrepo extends JpaRepository<notification, Long> {

    List<notification> findAllByRecipient_UserIdOrderByCreatedAtDesc(Long userId);

    List<notification> findAllByRecipient_UserIdAndReadFalseOrderByCreatedAtDesc(Long userId);

    long countByRecipient_UserIdAndReadFalse(Long userId);
}