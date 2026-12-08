
package com.smartcampus.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.service.StudentFeedbackService;

@Controller
public class StudentFeedbackController {

    private final StudentFeedbackService feedbackService;

    public StudentFeedbackController(
            StudentFeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // Open student feedback page
    @GetMapping("/student/feedback")
    public String feedbackPage(
            Principal principal,
            Model model) {

        model.addAttribute(
                "myFeedback",
                feedbackService.getMyFeedback(principal.getName()));

        return "student/feedback";
    }

    // Submit a new review
    @PostMapping("/student/feedback/submit")
    public String submitFeedback(
            Principal principal,
            @RequestParam("feedbackType") String feedbackType,
            @RequestParam("title") String title,
            @RequestParam("comment") String comment,
            @RequestParam("rating") int rating,
            RedirectAttributes redirectAttributes) {

        try {
            feedbackService.submitFeedback(
                    principal.getName(),
                    feedbackType,
                    title,
                    comment,
                    rating);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Feedback submitted successfully! It will appear on the Common Board after admin approval.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/student/feedback";
    }
}
