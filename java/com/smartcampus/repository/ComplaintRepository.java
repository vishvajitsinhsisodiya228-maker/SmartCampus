package com.smartcampus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.entity.User;

@Repository
public interface ComplaintRepository
        extends JpaRepository<Complaint, Long> {


    // ==========================================
    // STUDENT COMPLAINT METHODS
    // ==========================================

    List<Complaint> findByStudentOrderByCreatedAtDesc(
            User student);

    Optional<Complaint> findByIdAndStudent(
            Long id,
            User student);

    long countByStudent(
            User student);

    long countByStudentAndStatus(
            User student,
            ComplaintStatus status);


    // ==========================================
    // ADMIN COMPLAINT METHODS
    // ==========================================

    // Get all complaints - newest first
    List<Complaint> findAllByOrderByCreatedAtDesc();

    // Count complaints by status
    long countByStatus(
            ComplaintStatus status);


    // ==========================================
    // TECHNICIAN COMPLAINT METHODS
    // ==========================================

    // Get complaints assigned to technician
    List<Complaint> findByTechnicianOrderByCreatedAtDesc(
            User technician);

    // Count complaints assigned to technician
    long countByTechnician(
            User technician);

    // Count technician complaints by status
    long countByTechnicianAndStatus(
            User technician,
            ComplaintStatus status);

    // Find a specific complaint assigned to a technician
    Optional<Complaint> findByIdAndTechnician(
            Long id,
            User technician);

}