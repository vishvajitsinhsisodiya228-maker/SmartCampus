package com.smartcampus.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartcampus.entity.StudentFeedback;
import com.smartcampus.service.StudentFeedbackService;

@Controller
public class PublicFeedbackController {
    private final StudentFeedbackService feedbackService;

    public PublicFeedbackController(StudentFeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    // Public page: only administrator-approved reviews are shown.
    @GetMapping({"/feedback", "/reviews"})
    public String publicFeedback(Model model) {
        List<StudentFeedback> approved = feedbackService.getApprovedFeedback();
        double average = approved.stream().mapToInt(StudentFeedback::getRating).average().orElse(0.0);
        Map<Integer, Long> counts = approved.stream().collect(Collectors.groupingBy(
                StudentFeedback::getRating, Collectors.counting()));

        model.addAttribute("reviews", approved);
        model.addAttribute("totalReviews", approved.size());
        model.addAttribute("averageRating", average);
        model.addAttribute("rating5", counts.getOrDefault(5, 0L));
        model.addAttribute("rating4", counts.getOrDefault(4, 0L));
        model.addAttribute("rating3", counts.getOrDefault(3, 0L));
        model.addAttribute("rating2", counts.getOrDefault(2, 0L));
        model.addAttribute("rating1", counts.getOrDefault(1, 0L));
        return "public/feedback-reviews";
    }
}
