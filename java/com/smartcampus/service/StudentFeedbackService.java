
package com.smartcampus.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartcampus.entity.StudentFeedback;
import com.smartcampus.entity.User;
import com.smartcampus.repository.StudentFeedbackRepository;
import com.smartcampus.repository.UserRepository;

@Service
public class StudentFeedbackService {

    private final StudentFeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "CAMPUS_EXPERIENCE",
            "MAINTENANCE_SERVICE",
            "WEBSITE_USEFULNESS"
    );

    public StudentFeedbackService(
            StudentFeedbackRepository feedbackRepository,
            UserRepository userRepository) {

        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
    }

    // Submit feedback from the logged-in student
    @Transactional
    public StudentFeedback submitFeedback(
            String email,
            String feedbackType,
            String title,
            String comment,
            int rating) {

        if (feedbackType == null
                || !ALLOWED_TYPES.contains(feedbackType)) {
            throw new IllegalArgumentException(
                    "Please select a valid feedback category.");
        }

        if (title == null || title.isBlank()
                || title.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Title is required and must be at most 150 characters.");
        }

        if (comment == null || comment.isBlank()
                || comment.trim().length() > 2000) {
            throw new IllegalArgumentException(
                    "Feedback is required and must be at most 2000 characters.");
        }

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found."));

        StudentFeedback feedback = new StudentFeedback();
        feedback.setStudent(student);
        feedback.setFeedbackType(feedbackType);
        feedback.setTitle(title.trim());
        feedback.setComment(comment.trim());
        feedback.setRating(rating);
        feedback.setStatus("PENDING");
        feedback.setCreatedAt(LocalDateTime.now());

        return feedbackRepository.save(feedback);
    }

    // Get approved feedback for the shared reviews board
    @Transactional(readOnly = true)
    public List<StudentFeedback> getApprovedFeedback() {
        return feedbackRepository
                .findByStatusOrderByCreatedAtDesc("APPROVED");
    }

    // Get feedback submitted by a particular student
    @Transactional(readOnly = true)
    public List<StudentFeedback> getMyFeedback(String email) {
        return feedbackRepository
                .findByStudent_EmailOrderByCreatedAtDesc(email);
    }

    // Admin: get feedback awaiting approval
    @Transactional(readOnly = true)
    public List<StudentFeedback> getPendingFeedback() {
        return feedbackRepository
                .findByStatusOrderByCreatedAtAsc("PENDING");
    }

    // Admin: get all feedback
    @Transactional(readOnly = true)
    public List<StudentFeedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    // Admin: approve feedback
    @Transactional
    public void approveFeedback(Long id) {
        StudentFeedback feedback = getFeedbackOrThrow(id);
        feedback.setStatus("APPROVED");
        feedback.setReviewedAt(LocalDateTime.now());
        feedbackRepository.save(feedback);
    }

    // Admin: reject feedback
    @Transactional
    public void rejectFeedback(Long id) {
        StudentFeedback feedback = getFeedbackOrThrow(id);
        feedback.setStatus("REJECTED");
        feedback.setReviewedAt(LocalDateTime.now());
        feedbackRepository.save(feedback);
    }

    // Admin: permanently delete feedback
    @Transactional
    public void deleteFeedback(Long id) {
        StudentFeedback feedback = getFeedbackOrThrow(id);
        feedbackRepository.delete(feedback);
    }

    // Count pending feedback
    @Transactional(readOnly = true)
    public long countPendingFeedback() {
        return feedbackRepository.countByStatus("PENDING");
    }

    // Count feedback by rating among approved reviews only
    @Transactional(readOnly = true)
    public long countApprovedByRating(int rating) {
        return feedbackRepository.countByStatusAndRating(
                "APPROVED", rating);
    }

    private StudentFeedback getFeedbackOrThrow(Long id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Feedback not found: " + id));
    }
}
