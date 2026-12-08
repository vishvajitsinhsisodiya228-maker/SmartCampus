package com.smartcampus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.Role;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.BuildingMaintenanceService;

@Controller
public class BuildingMaintenanceController {
    private final BuildingMaintenanceService service;
    private final UserRepository userRepository;

    public BuildingMaintenanceController(BuildingMaintenanceService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @GetMapping("/admin/building-maintenance")
    public String showBuildingMaintenance(Model model) {
        model.addAttribute("buildingAlerts", service.getBuildingAlerts());
        model.addAttribute("maintenanceTasks", service.getMaintenanceTasks());
        model.addAttribute("technicians", userRepository.findByRole(Role.TECHNICIAN));
        model.addAttribute("lookbackDays", 15);
        model.addAttribute("alertThreshold", 20);
        return "admin/building-maintenance";
    }

    @PostMapping("/admin/building-maintenance/assign")
    public String assignTechnician(@RequestParam("taskId") Long taskId,
            @RequestParam("technicianId") Long technicianId, RedirectAttributes redirectAttributes) {
        try {
            service.assignTechnician(taskId, technicianId);
            redirectAttributes.addFlashAttribute("successMessage", "Technician assigned successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage() == null ? "Unable to assign technician." : ex.getMessage());
        }
        return "redirect:/admin/building-maintenance";
    }
}
