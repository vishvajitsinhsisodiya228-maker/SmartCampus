
package com.smartcampus.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.MaintenanceTask;
import com.smartcampus.entity.User;
import com.smartcampus.repository.MaintenanceTaskRepository;

@Service
public class BuildingMaintenanceService {

    private static final int LOOKBACK_DAYS = 15;
    private static final long ALERT_THRESHOLD = 20;

    private final ComplaintService complaintService;
    private final MaintenanceTaskRepository maintenanceTaskRepository;
    private final com.smartcampus.repository.UserRepository userRepository;

    public BuildingMaintenanceService(
            ComplaintService complaintService,
            MaintenanceTaskRepository maintenanceTaskRepository,
            com.smartcampus.repository.UserRepository userRepository) {
        this.complaintService = complaintService;
        this.maintenanceTaskRepository = maintenanceTaskRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<BuildingAlert> getBuildingAlerts() {

        LocalDate today = LocalDate.now();
        LocalDate periodStart = today.minusDays(LOOKBACK_DAYS - 1L);

        LocalDateTime startDateTime = periodStart.atStartOfDay();
        LocalDateTime endDateTime = today.plusDays(1).atStartOfDay();

        Map<String, List<Complaint>> groupedComplaints =
                complaintService.getAllComplaints()
                        .stream()
                        .filter(complaint ->
                                complaint.getLocation() != null
                                && !complaint.getLocation().isBlank())
                        .filter(complaint ->
                                complaint.getCreatedAt() != null)
                        .filter(complaint -> {
                            LocalDateTime createdAt =
                                    complaint.getCreatedAt();

                            return !createdAt.isBefore(startDateTime)
                                    && createdAt.isBefore(endDateTime);
                        })
                        .filter(complaint ->
                                complaint.getStatus() != null
                                && !"RESOLVED".equalsIgnoreCase(
                                        complaint.getStatus().toString()))
                        .collect(Collectors.groupingBy(
                                complaint ->
                                        complaint.getLocation().trim(),
                                TreeMap::new,
                                Collectors.toList()
                        ));

        List<BuildingAlert> alerts = new ArrayList<>();

        for (Map.Entry<String, List<Complaint>> entry
                : groupedComplaints.entrySet()) {

            List<Complaint> complaints = entry.getValue();

            Map<String, Long> categoryCounts = complaints.stream()
                    .collect(Collectors.groupingBy(
                            complaint ->
                                    complaint.getCategory() == null
                                            ? "OTHER"
                                            : complaint.getCategory().toString(),
                            TreeMap::new,
                            Collectors.counting()
                    ));

            // A task already exists if this building has a task whose analysis
            // period overlaps the current rolling 15-day window.
            boolean taskExists =
                    maintenanceTaskRepository
                            .existsByBuildingIgnoreCaseAndPeriodEndGreaterThanEqual(
                                    entry.getKey(), periodStart);

            boolean thresholdReached = complaints.size() >= ALERT_THRESHOLD;

            // Option A: create the task automatically when the threshold is reached.
            // The overlap check prevents a duplicate task on every page refresh/day.
            if (thresholdReached && !taskExists) {
                MaintenanceTask task = new MaintenanceTask();
                task.setBuilding(entry.getKey());
                task.setComplaintCount(complaints.size());
                task.setPeriodStart(periodStart);
                task.setPeriodEnd(today);
                task.setDescription(
                        "Automatically generated maintenance task for "
                                + entry.getKey() + ". Unresolved complaints in the last "
                                + LOOKBACK_DAYS + " days: " + complaints.size()
                                + ". Categories: "
                                + categoryCounts.entrySet().stream()
                                        .map(item -> item.getKey() + ": " + item.getValue())
                                        .collect(Collectors.joining(", ")));
                task.setStatus("PENDING_ASSIGNMENT");
                task.setApprovedBy("SYSTEM - AUTOMATIC");
                maintenanceTaskRepository.save(task);
                taskExists = true;
            }

            alerts.add(new BuildingAlert(
                    entry.getKey(),
                    complaints.size(),
                    categoryCounts,
                    periodStart,
                    today,
                    thresholdReached,
                    taskExists
            ));
        }

        alerts.sort(
                Comparator.comparingLong(
                        BuildingAlert::getOpenComplaintCount
                ).reversed()
        );

        return alerts;
    }

    public List<MaintenanceTask> getMaintenanceTasks() {
        return maintenanceTaskRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<MaintenanceTask> getTechnicianMaintenanceTasks(String email) {
        User technician = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Technician account not found."));
        return maintenanceTaskRepository.findByTechnicianOrderByCreatedAtDesc(technician);
    }

    @Transactional
    public void assignTechnician(Long taskId, Long technicianId) {
        MaintenanceTask task = maintenanceTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Maintenance task not found."));
        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Technician not found."));
        if (technician.getRole() != com.smartcampus.entity.Role.TECHNICIAN) {
            throw new IllegalArgumentException("Selected user is not a technician.");
        }
        task.setTechnician(technician);
        if (!"COMPLETED".equalsIgnoreCase(task.getStatus())) {
            task.setStatus("ASSIGNED");
        }
        maintenanceTaskRepository.save(task);
    }

    @Transactional
    public void updateTechnicianTaskStatus(Long taskId, String email, String status) {
        if (!"IN_PROGRESS".equals(status) && !"COMPLETED".equals(status)) {
            throw new IllegalArgumentException("Invalid maintenance task status.");
        }
        User technician = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Technician account not found."));
        MaintenanceTask task = maintenanceTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Maintenance task not found."));
        if (task.getTechnician() == null || !task.getTechnician().getId().equals(technician.getId())) {
            throw new IllegalArgumentException("This maintenance task is not assigned to your account.");
        }
        task.setStatus(status);
        maintenanceTaskRepository.save(task);
    }

    @Transactional
    public MaintenanceTask approveMaintenanceTask(
            String building,
            String approvedBy) {

        if (building == null || building.isBlank()) {
            throw new IllegalArgumentException(
                    "Building name is required.");
        }

        LocalDate today = LocalDate.now();
        LocalDate periodStart =
                today.minusDays(LOOKBACK_DAYS - 1L);

        BuildingAlert alert = getBuildingAlerts()
                .stream()
                .filter(item ->
                        item.getBuilding().equalsIgnoreCase(
                                building.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No complaints found for this building "
                                + "in the selected period."));

        if (alert.getOpenComplaintCount() < ALERT_THRESHOLD) {
            throw new IllegalStateException(
                    "Maintenance task requires at least "
                            + ALERT_THRESHOLD
                            + " open complaints.");
        }

        if (maintenanceTaskRepository
                .existsByBuildingIgnoreCaseAndPeriodStartAndPeriodEnd(
                        alert.getBuilding(),
                        periodStart,
                        today)) {
            throw new IllegalStateException(
                    "A maintenance task already exists "
                            + "for this building and period.");
        }

        MaintenanceTask task = new MaintenanceTask();
        task.setBuilding(alert.getBuilding());
        task.setComplaintCount(alert.getOpenComplaintCount());
        task.setPeriodStart(periodStart);
        task.setPeriodEnd(today);
        task.setDescription(
                "Admin-approved maintenance for "
                        + alert.getBuilding()
                        + ". Open complaints in the last "
                        + LOOKBACK_DAYS + " days: "
                        + alert.getOpenComplaintCount()
                        + ". Categories: "
                        + alert.getCategorySummary());
        task.setStatus("APPROVED");
        task.setApprovedBy(
                approvedBy == null || approvedBy.isBlank()
                        ? "ADMIN"
                        : approvedBy);

        return maintenanceTaskRepository.save(task);
    }

    public static class BuildingAlert {

        private final String building;
        private final long openComplaintCount;
        private final Map<String, Long> categoryCounts;
        private final LocalDate periodStart;
        private final LocalDate periodEnd;
        private final boolean alert;
        private final boolean taskExists;

        public BuildingAlert(
                String building,
                long openComplaintCount,
                Map<String, Long> categoryCounts,
                LocalDate periodStart,
                LocalDate periodEnd,
                boolean alert,
                boolean taskExists) {

            this.building = building;
            this.openComplaintCount = openComplaintCount;
            this.categoryCounts =
                    new LinkedHashMap<>(categoryCounts);
            this.periodStart = periodStart;
            this.periodEnd = periodEnd;
            this.alert = alert;
            this.taskExists = taskExists;
        }

        public String getBuilding() {
            return building;
        }

        public long getOpenComplaintCount() {
            return openComplaintCount;
        }

        public Map<String, Long> getCategoryCounts() {
            return categoryCounts;
        }

        public LocalDate getPeriodStart() {
            return periodStart;
        }

        public LocalDate getPeriodEnd() {
            return periodEnd;
        }

        public boolean isAlert() {
            return alert;
        }

        public boolean isTaskExists() {
            return taskExists;
        }

        public String getCategorySummary() {
            return categoryCounts.entrySet()
                    .stream()
                    .map(entry ->
                            entry.getKey() + ": " + entry.getValue())
                    .collect(Collectors.joining(", "));
        }
    }
}
