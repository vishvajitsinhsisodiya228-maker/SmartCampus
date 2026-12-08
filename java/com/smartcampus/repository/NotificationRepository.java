package com.smartcampus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcampus.entity.Notification;
import com.smartcampus.entity.User;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Get all notifications of a specific user
    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    // Count unread notifications
    long countByUserAndReadFalse(User user);

    // Get unread notifications
    List<Notification> findByUserAndReadFalseOrderByCreatedAtDesc(User user);
}