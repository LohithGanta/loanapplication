package com.example.user.repository;

import com.example.user.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientEmailOrderByCreatedAtDesc(String recipientEmail);

    @Query("select count(n) from Notification n where n.recipientEmail = :email and n.read = false")
    long countUnread(@Param("email") String email);

    @Modifying
    @Query("update Notification n set n.read = true where n.recipientEmail = :email and n.read = false")
    int markAllRead(@Param("email") String email);
}
