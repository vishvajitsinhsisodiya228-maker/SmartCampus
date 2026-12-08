
package com.smartcampus.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.StudentFeedback;
import com.smartcampus.service.StudentFeedbackService;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminFeedbackController {

    private final StudentFeedbackService feedbackService;

    public AdminFeedbackController(
            StudentFeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // Existing admin feedback management page
    @GetMapping("/admin/feedback")
    public String feedbackManagement(Model model) {

        model.addAttribute(
                "pendingFeedback",
                feedbackService.getPendingFeedback());

        model.addAttribute(
                "allFeedback",
                feedbackService.getAllFeedback());

        model.addAttribute(
                "pendingCount",
                feedbackService.countPendingFeedback());

        return "admin/feedback-management";
    }

    // NEW: Feedback analytics dashboard
    @GetMapping("/admin/feedback/analytics")
    public String feedbackAnalytics(Model model) {

        List<StudentFeedback> allFeedback =
                feedbackService.getAllFeedback();

        List<StudentFeedback> approvedFeedback =
                feedbackService.getApprovedFeedback();

        long rejectedCount = allFeedback.stream()
                .filter(feedback ->
                        "REJECTED".equals(feedback.getStatus()))
                .count();

        double averageRating = approvedFeedback.stream()
                .mapToInt(StudentFeedback::getRating)
                .average()
                .orElse(0.0);

        model.addAttribute("totalFeedback", allFeedback.size());
        model.addAttribute(
                "pendingCount",
                feedbackService.countPendingFeedback());
        model.addAttribute(
                "approvedCount",
                approvedFeedback.size());
        model.addAttribute("rejectedCount", rejectedCount);
        model.addAttribute("averageRating", averageRating);

        for (int rating = 1; rating <= 5; rating++) {
            model.addAttribute(
                    "rating" + rating,
                    feedbackService.countApprovedByRating(rating));
        }

        return "admin/feedback-analytics";
    }

    // NEW: All approved reviews page
    @GetMapping("/admin/feedback/reviews")
    public String feedbackReviews(Model model) {

        model.addAttribute(
                "reviews",
                feedbackService.getApprovedFeedback());

        return "admin/feedback-reviews";
    }

    // Existing approve functionality
    @PostMapping("/admin/feedback/{id}/approve")
    public String approveFeedback(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            feedbackService.approveFeedback(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Feedback approved successfully.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/admin/feedback";
    }

    // Admin: permanently delete feedback
    @PostMapping("/admin/feedback/{id}/delete")
    public String deleteFeedback(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            feedbackService.deleteFeedback(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Feedback deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/admin/feedback";
    }

    // Existing reject functionality
    @PostMapping("/admin/feedback/{id}/reject")
    public String rejectFeedback(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            feedbackService.rejectFeedback(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Feedback rejected successfully.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/admin/feedback";
    }
}
