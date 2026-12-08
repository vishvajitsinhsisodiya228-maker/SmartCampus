
package com.smartcampus.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcampus.entity.StudentFeedback;

@Repository
public interface StudentFeedbackRepository
        extends JpaRepository<StudentFeedback, Long> {

    // Common Board: show approved feedback with student details
    @EntityGraph(attributePaths = {"student"})
    List<StudentFeedback> findByStatusOrderByCreatedAtDesc(
            String status);

    // Admin: show feedback awaiting approval
    List<StudentFeedback> findByStatusOrderByCreatedAtAsc(
            String status);

    // Student: show their own feedback
    List<StudentFeedback> findByStudent_EmailOrderByCreatedAtDesc(
            String email);

    // Count feedback by status
    long countByStatus(String status);

    // Count feedback by status and star rating
    long countByStatusAndRating(String status, int rating);
}
