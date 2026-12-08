package com.smartcampus.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.User;
import com.smartcampus.repository.ComplaintRepository;
import com.smartcampus.repository.UserRepository;

@Controller
public class TechnicianComplaintController {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public TechnicianComplaintController(
            ComplaintRepository complaintRepository,
            UserRepository userRepository) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    // =====================================================
    // TECHNICIAN - VIEW COMPLAINT DETAILS
    // =====================================================

    @GetMapping("/technician/complaints/{id}")
    public String viewComplaintDetails(
            @PathVariable("id") Long complaintId,
            Principal principal,
            Model model) {

        // Logged-in technician
        User technician =
                userRepository.findByEmail(principal.getName())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Technician not found"));

        // Find complaint assigned to this technician
        Complaint complaint =
                complaintRepository
                        .findByIdAndTechnician(
                                complaintId,
                                technician)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Complaint not assigned to this technician"));

        model.addAttribute(
                "complaint",
                complaint);

        return "technician/complaint-details";
    }
}