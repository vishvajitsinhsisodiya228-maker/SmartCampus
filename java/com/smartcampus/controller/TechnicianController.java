package com.smartcampus.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.service.BuildingMaintenanceService;
import com.smartcampus.service.ComplaintService;

@Controller
public class TechnicianController {
    private final ComplaintService complaintService;
    private final BuildingMaintenanceService buildingMaintenanceService;

    public TechnicianController(ComplaintService complaintService,
            BuildingMaintenanceService buildingMaintenanceService) {
        this.complaintService = complaintService;
        this.buildingMaintenanceService = buildingMaintenanceService;
    }

    @PostMapping("/technician/complaints/{id}/status")
    public String updateComplaintStatus(@PathVariable("id") Long complaintId,
            @RequestParam("status") ComplaintStatus status, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            complaintService.updateTechnicianComplaintStatus(complaintId, status, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Complaint status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Unable to update complaint status.");
        }
        return "redirect:/technician/dashboard";
    }

    @PostMapping("/technician/maintenance/{id}/status")
    public String updateMaintenanceStatus(@PathVariable("id") Long taskId,
            @RequestParam("status") String status, Principal principal,
            RedirectAttributes redirectAttributes) {
        try {
            buildingMaintenanceService.updateTechnicianTaskStatus(taskId, principal.getName(), status);
            redirectAttributes.addFlashAttribute("success", "Maintenance task status updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage() == null ? "Unable to update maintenance task." : e.getMessage());
        }
        return "redirect:/technician/dashboard#maintenance-tasks";
    }
}
