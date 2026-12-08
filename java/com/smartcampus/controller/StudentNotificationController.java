package com.smartcampus.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.service.NotificationService;

@Controller
public class StudentNotificationController {

    private final NotificationService notificationService;

    public StudentNotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // ==========================================
    // SHOW STUDENT NOTIFICATIONS
    // ==========================================

    @GetMapping("/student/notifications")
    public String showNotifications(
            Principal principal,
            Model model) {

        String email = principal.getName();

        model.addAttribute(
                "notifications",
                notificationService.getStudentNotifications(email)
        );

        model.addAttribute(
                "unreadCount",
                notificationService.countUnreadNotifications(email)
        );

        return "student/notifications";
    }

    // ==========================================
    // MARK ONE NOTIFICATION AS READ
    // ==========================================

    @PostMapping("/student/notifications/{id}/read")
    public String markAsRead(
            @PathVariable("id") Long notificationId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            notificationService.markAsRead(
                    notificationId,
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Notification marked as read."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to update notification."
            );
        }

        return "redirect:/student/notifications";
    }

    // ==========================================
    // MARK ALL AS READ
    // ==========================================

    @PostMapping("/student/notifications/read-all")
    public String markAllAsRead(
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            notificationService.markAllAsRead(
                    principal.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "All notifications marked as read."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to update notifications."
            );
        }

        return "redirect:/student/notifications";
    }
}