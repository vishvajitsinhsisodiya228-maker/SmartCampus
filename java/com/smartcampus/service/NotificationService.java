package com.smartcampus.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartcampus.entity.Notification;
import com.smartcampus.entity.User;
import com.smartcampus.repository.NotificationRepository;
import com.smartcampus.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // CREATE NOTIFICATION
    // ==========================================

    public Notification createNotification(
            User user,
            String message) {

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setMessage(message);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    // ==========================================
    // GET STUDENT NOTIFICATIONS
    // ==========================================

    public List<Notification> getStudentNotifications(
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        return notificationRepository
                .findByUserOrderByCreatedAtDesc(user);
    }

    // ==========================================
    // COUNT UNREAD NOTIFICATIONS
    // ==========================================

    public long countUnreadNotifications(
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        return notificationRepository
                .countByUserAndReadFalse(user);
    }

    // ==========================================
    // MARK ONE NOTIFICATION AS READ
    // ==========================================

    public void markAsRead(
            Long notificationId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Notification notification =
                notificationRepository.findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        // Security check:
        // Student can only read their own notification
        if (!notification.getUser().getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "Unauthorized notification access");
        }

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    // ==========================================
    // MARK ALL NOTIFICATIONS AS READ
    // ==========================================

    public void markAllAsRead(
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<Notification> notifications =
                notificationRepository
                .findByUserAndReadFalseOrderByCreatedAtDesc(user);

        for (Notification notification : notifications) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(notifications);
    }
}