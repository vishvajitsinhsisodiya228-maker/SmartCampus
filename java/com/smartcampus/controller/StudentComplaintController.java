package com.smartcampus.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.ComplaintCategory;
import com.smartcampus.entity.ComplaintPriority;
import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.entity.User;
import com.smartcampus.repository.ComplaintRepository;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.ComplaintService;

@Controller
public class StudentComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public StudentComplaintController(
            ComplaintService complaintService,
            ComplaintRepository complaintRepository,
            UserRepository userRepository) {

        this.complaintService = complaintService;
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }


    // ==========================================
    // OPEN COMPLAINT FORM
    // ==========================================

    @GetMapping("/student/complaint/new")
    public String showComplaintForm(Model model) {

        model.addAttribute(
                "categories",
                ComplaintCategory.values()
        );

        model.addAttribute(
                "priorities",
                ComplaintPriority.values()
        );

        return "student/complaint-form";
    }


    // ==========================================
    // CREATE COMPLAINT
    // ==========================================

    @PostMapping("/student/complaint/create")
    public String createComplaint(

            @RequestParam String title,

            @RequestParam String description,

            @RequestParam ComplaintCategory category,

            @RequestParam ComplaintPriority priority,

            @RequestParam String location,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        complaintService.createComplaint(

                principal.getName(),

                title,

                description,

                category,

                priority,

                location
        );

        redirectAttributes.addFlashAttribute(
                "success",
                "Complaint submitted successfully!"
        );

        return "redirect:/student/complaints";
    }


    // ==========================================
    // DISPLAY STUDENT COMPLAINTS
    // ==========================================

    @GetMapping("/student/complaints")
    public String showComplaints(

            Principal principal,

            Model model) {

        String email = principal.getName();


        // Display all complaints
        model.addAttribute(
                "complaints",
                complaintService.getStudentComplaints(email)
        );


        // Total complaints count
        model.addAttribute(
                "totalCount",
                complaintService.countStudentComplaints(email)
        );


        // Pending complaints count
        model.addAttribute(
                "pendingCount",
                complaintService.countByStatus(
                        email,
                        ComplaintStatus.PENDING
                )
        );


        // Resolved complaints count
        model.addAttribute(
                "resolvedCount",
                complaintService.countByStatus(
                        email,
                        ComplaintStatus.RESOLVED
                )
        );


        return "student/complaints";
    }


    // ==========================================
    // VIEW COMPLAINT DETAILS
    // ==========================================

    @GetMapping("/student/complaints/{id}")
    public String viewComplaintDetails(

            @PathVariable("id") Long complaintId,

            Principal principal,

            Model model) {

        // Find logged-in student
        User student =
                userRepository.findByEmail(principal.getName())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Student not found"
                        ));


        // Find complaint belonging to this student
        Complaint complaint =
                complaintRepository
                        .findByIdAndStudent(
                                complaintId,
                                student
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Complaint not found"
                                ));


        // Send complaint to Thymeleaf
        model.addAttribute(
                "complaint",
                complaint
        );


        return "student/complaint-details";
    }
}