package com.smartcampus.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.ComplaintCategory;
import com.smartcampus.entity.ComplaintPriority;
import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.entity.User;
import com.smartcampus.repository.ComplaintRepository;
import com.smartcampus.repository.UserRepository;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            EmailService emailService,
            NotificationService notificationService) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }

    // ==========================================
    // STUDENT - CREATE COMPLAINT
    // ==========================================

    public Complaint createComplaint(
            String email,
            String title,
            String description,
            ComplaintCategory category,
            ComplaintPriority priority,
            String location) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Complaint complaint = new Complaint();

        complaint.setTitle(title);
        complaint.setDescription(description);
        complaint.setCategory(category);
        complaint.setPriority(priority);
        complaint.setLocation(location);

        complaint.setStatus(
                ComplaintStatus.PENDING);

        complaint.setStudent(student);

        Complaint savedComplaint =
                complaintRepository.save(complaint);

        // Send complaint confirmation email
        emailService.sendComplaintConfirmationEmail(
                student.getEmail(),
                student.getFullName(),
                savedComplaint.getId(),
                savedComplaint.getTitle(),
                savedComplaint.getLocation()
        );

        return savedComplaint;
    }


    // ==========================================
    // STUDENT - GET COMPLAINTS
    // ==========================================

    public List<Complaint> getStudentComplaints(
            String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return complaintRepository
                .findByStudentOrderByCreatedAtDesc(
                        student);
    }


    // ==========================================
    // STUDENT - GET SINGLE COMPLAINT
    // ==========================================

    public Complaint getStudentComplaintById(
            String email,
            Long complaintId) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return complaintRepository
                .findByIdAndStudent(
                        complaintId,
                        student)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Complaint not found"));
    }


    // ==========================================
    // STUDENT - TOTAL COUNT
    // ==========================================

    public long countStudentComplaints(
            String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return complaintRepository
                .countByStudent(student);
    }


    // ==========================================
    // STUDENT - STATUS COUNT
    // ==========================================

    public long countByStatus(
            String email,
            ComplaintStatus status) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return complaintRepository
                .countByStudentAndStatus(
                        student,
                        status);
    }


    // ==========================================
    // ADMIN - GET ALL COMPLAINTS
    // ==========================================

    public List<Complaint> getAllComplaints() {

        return complaintRepository
                .findAllByOrderByCreatedAtDesc();
    }


    // ==========================================
    // ADMIN - TOTAL COMPLAINTS
    // ==========================================

    public long getTotalComplaintCount() {

        return complaintRepository.count();
    }


    // ==========================================
    // ADMIN - PENDING COUNT
    // ==========================================

    public long getPendingComplaintCount() {

        return complaintRepository
                .countByStatus(
                        ComplaintStatus.PENDING);
    }


    // ==========================================
    // ADMIN - IN PROGRESS COUNT
    // ==========================================

    public long getInProgressComplaintCount() {

        return complaintRepository
                .countByStatus(
                        ComplaintStatus.IN_PROGRESS);
    }


    // ==========================================
    // ADMIN - RESOLVED COUNT
    // ==========================================

    public long getResolvedComplaintCount() {

        return complaintRepository
                .countByStatus(
                        ComplaintStatus.RESOLVED);
    }


    // ==========================================
    // ADMIN - UPDATE STATUS
    // ==========================================

    public Complaint updateComplaintStatus(
            Long complaintId,
            ComplaintStatus status) {

        Complaint complaint =
                complaintRepository
                        .findById(complaintId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Complaint not found"));

        complaint.setStatus(status);

        Complaint updatedComplaint =
                complaintRepository.save(complaint);

        // Create student notification
        User student = updatedComplaint.getStudent();

        if (student != null) {

            notificationService.createNotification(
                    student,
                    "Complaint #" +
                    updatedComplaint.getId() +
                    " status has been updated to " +
                    updatedComplaint.getStatus().name() +
                    "."
            );
        }

        return updatedComplaint;
    }


    // ==========================================
    // ADMIN - ASSIGN TECHNICIAN
    // ==========================================

    public Complaint assignTechnician(
            Long complaintId,
            Long technicianId) {

        Complaint complaint =
                complaintRepository
                        .findById(complaintId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Complaint not found"));

        User technician =
                userRepository
                        .findById(technicianId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Technician not found"));

        // Make sure selected user is a technician
        if (technician.getRole() == null ||
                !"TECHNICIAN".equals(
                        technician.getRole().name())) {

            throw new RuntimeException(
                    "Selected user is not a technician");
        }

        complaint.setTechnician(technician);

        // When technician is assigned,
        // automatically move complaint to IN_PROGRESS
        if (complaint.getStatus() ==
                ComplaintStatus.PENDING) {

            complaint.setStatus(
                    ComplaintStatus.IN_PROGRESS);
        }

        Complaint updatedComplaint =
                complaintRepository.save(complaint);

        // Notify student about technician assignment
        User student = updatedComplaint.getStudent();

        if (student != null) {

            notificationService.createNotification(
                    student,
                    "Complaint #" +
                    updatedComplaint.getId() +
                    " has been assigned to a technician."
            );
        }

        return updatedComplaint;
    }


    // ==========================================
    // TECHNICIAN - GET ASSIGNED COMPLAINTS
    // ==========================================

    public List<Complaint> getTechnicianComplaints(
            String email) {

        User technician =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        return complaintRepository
                .findByTechnicianOrderByCreatedAtDesc(
                        technician);
    }


    // ==========================================
    // TECHNICIAN - TOTAL COUNT
    // ==========================================

    public long countTechnicianComplaints(
            String email) {

        User technician =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        return complaintRepository
                .countByTechnician(technician);
    }


    // ==========================================
    // TECHNICIAN - UPDATE ASSIGNED COMPLAINT STATUS
    // ==========================================

    public Complaint updateTechnicianComplaintStatus(
            Long complaintId,
            ComplaintStatus status,
            String email) {

        User technician =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Technician not found"));

        Complaint complaint =
                complaintRepository
                        .findByIdAndTechnician(
                                complaintId,
                                technician)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Complaint not assigned to this technician"));

        // Update complaint status
        complaint.setStatus(status);

        // Save updated complaint
        Complaint updatedComplaint =
                complaintRepository.save(complaint);


        // ==========================================
        // SEND STATUS UPDATE EMAIL TO STUDENT
        // ==========================================

        User student = updatedComplaint.getStudent();

        if (student != null &&
                student.getEmail() != null) {

            emailService.sendComplaintStatusUpdateEmail(
                    student.getEmail(),
                    student.getFullName(),
                    updatedComplaint.getId(),
                    updatedComplaint.getTitle(),
                    updatedComplaint.getStatus().name()
            );


            // ==========================================
            // CREATE STUDENT NOTIFICATION
            // ==========================================

            notificationService.createNotification(
                    student,
                    "Your complaint #" +
                    updatedComplaint.getId() +
                    " status has been updated to " +
                    updatedComplaint.getStatus().name() +
                    "."
            );
        }

        return updatedComplaint;
    }


    // ==========================================
    // TECHNICIAN - STATUS COUNT
    // ==========================================

    public long countTechnicianByStatus(
            String email,
            ComplaintStatus status) {

        User technician =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        return complaintRepository
                .countByTechnicianAndStatus(
                        technician,
                        status);
    }


    // ==========================================
    // ADMIN - TECHNICIAN ACTIVE COMPLAINT COUNT
    // ==========================================

    public long countTechnicianActiveComplaints(
            User technician) {

        long pending =
                complaintRepository.countByTechnicianAndStatus(
                        technician,
                        ComplaintStatus.PENDING
                );

        long inProgress =
                complaintRepository.countByTechnicianAndStatus(
                        technician,
                        ComplaintStatus.IN_PROGRESS
                );

        return pending + inProgress;
    }

}