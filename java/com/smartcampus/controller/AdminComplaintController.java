package com.smartcampus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.entity.Role;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.ComplaintService;

@Controller
public class AdminComplaintController {

    private final ComplaintService complaintService;
    private final UserRepository userRepository;


    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public AdminComplaintController(
            ComplaintService complaintService,
            UserRepository userRepository) {

        this.complaintService = complaintService;
        this.userRepository = userRepository;
    }


    // ==========================================
    // ADMIN - VIEW ALL COMPLAINTS
    // ==========================================

    @GetMapping("/admin/complaints")
    public String showAllComplaints(Model model) {

        // All complaints
        model.addAttribute(
                "complaints",
                complaintService.getAllComplaints()
        );


        // Statistics
        model.addAttribute(
                "totalCount",
                complaintService.getTotalComplaintCount()
        );

        model.addAttribute(
                "pendingCount",
                complaintService.getPendingComplaintCount()
        );

        model.addAttribute(
                "inProgressCount",
                complaintService.getInProgressComplaintCount()
        );

        model.addAttribute(
                "resolvedCount",
                complaintService.getResolvedComplaintCount()
        );


        // ==========================================
        // COMPLAINT STATUS OPTIONS
        // ==========================================

        model.addAttribute(
                "statuses",
                ComplaintStatus.values()
        );


        // ==========================================
        // TECHNICIAN LIST
        // ==========================================

        model.addAttribute(
                "technicians",
                userRepository.findByRole(Role.TECHNICIAN)
        );


        return "admin/complaints";
    }


    // ==========================================
    // ADMIN - UPDATE COMPLAINT STATUS
    // ==========================================

    @PostMapping("/admin/complaints/{id}/status")
    public String updateComplaintStatus(
            @PathVariable("id") Long complaintId,
            @RequestParam("status") ComplaintStatus status,
            RedirectAttributes redirectAttributes) {

        try {

            complaintService.updateComplaintStatus(
                    complaintId,
                    status
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Complaint status updated successfully!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to update complaint status."
            );
        }

        return "redirect:/admin/complaints";
    }


    // ==========================================
    // ADMIN - ASSIGN TECHNICIAN
    // ==========================================

    @PostMapping("/admin/complaints/{id}/assign-technician")
    public String assignTechnician(
            @PathVariable("id") Long complaintId,
            @RequestParam("technicianId") Long technicianId,
            RedirectAttributes redirectAttributes) {

        try {

            complaintService.assignTechnician(
                    complaintId,
                    technicianId
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Technician assigned successfully!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to assign technician."
            );
        }

        return "redirect:/admin/complaints";
    }
}