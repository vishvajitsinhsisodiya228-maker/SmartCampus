package com.smartcampus.controller;

import java.security.Principal;
import java.time.Month;
import java.time.Year;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Set;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpServletRequest;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.User;
import com.smartcampus.repository.ComplaintRepository;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.repository.MaintenanceTaskRepository;
import com.smartcampus.service.ComplaintService;
import com.smartcampus.service.AnnouncementService;
import com.smartcampus.service.NotificationService;
import com.smartcampus.service.UserActivityService;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintService complaintService;
    private final NotificationService notificationService;
    private final AnnouncementService announcementService;
    private final UserActivityService userActivityService;
    private final MaintenanceTaskRepository maintenanceTaskRepository;

    public DashboardController(
            UserRepository userRepository,
            ComplaintRepository complaintRepository,
            ComplaintService complaintService,
            NotificationService notificationService,
            AnnouncementService announcementService,
            UserActivityService userActivityService,
            MaintenanceTaskRepository maintenanceTaskRepository) {

        this.userRepository = userRepository;
        this.complaintRepository = complaintRepository;
        this.complaintService = complaintService;
        this.notificationService = notificationService;
        this.announcementService = announcementService;
        this.userActivityService = userActivityService;
        this.maintenanceTaskRepository = maintenanceTaskRepository;
    }

    // =====================================================
    // MAIN DASHBOARD
    // =====================================================

    @GetMapping("/dashboard")
    public String dashboard() {
        return "redirect:/student/dashboard";
    }

    // =====================================================
    // STUDENT DASHBOARD
    // =====================================================

    @GetMapping("/student/dashboard")
    public String studentDashboard(
            Principal principal,
            Model model) {

        String email = principal.getName();

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        model.addAttribute("student", student);
        model.addAttribute("studentId", student.getId());
        model.addAttribute("studentName", student.getFullName());
        model.addAttribute("studentEmail", student.getEmail());

        model.addAttribute(
                "complaints",
                complaintService.getStudentComplaints(email)
        );

        model.addAttribute(
                "totalCount",
                complaintService.countStudentComplaints(email)
        );

        model.addAttribute(
                "pendingCount",
                complaintService.countByStatus(
                        email,
                        ComplaintStatus.PENDING
                )
        );

        model.addAttribute(
                "inProgressCount",
                complaintService.countByStatus(
                        email,
                        ComplaintStatus.IN_PROGRESS
                )
        );

        model.addAttribute(
                "resolvedCount",
                complaintService.countByStatus(
                        email,
                        ComplaintStatus.RESOLVED
                )
        );

        model.addAttribute(
                "unreadNotificationCount",
                notificationService.countUnreadNotifications(email)
        );

        // Published campus announcements
        model.addAttribute(
                "announcements",
                announcementService.getPublishedAnnouncements()
        );

        return "student/dashboard";
    }

    // =====================================================
    // ADMIN DASHBOARD
    // =====================================================

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            @RequestParam(value = "year", required = false) Integer year,
            Model model) {

        // -------------------------------------------------
        // COMPLAINT DATA
        // -------------------------------------------------

        model.addAttribute(
                "complaints",
                complaintService.getAllComplaints()
        );

        // -------------------------------------------------
        // MONTH-WISE ANALYTICS (REAL DATABASE DATA)
        // -------------------------------------------------
        List<Complaint> allComplaints = complaintService.getAllComplaints();
        int currentYear = Year.now().getValue();
        int selectedYear = (year == null) ? currentYear : year;

        Set<Integer> availableYears = new LinkedHashSet<>();
        availableYears.add(currentYear);
        for (Complaint item : allComplaints) {
            if (item.getCreatedAt() != null) {
                availableYears.add(item.getCreatedAt().getYear());
            }
        }
        List<Integer> reportYears = new ArrayList<>(availableYears);
        reportYears.sort(Comparator.reverseOrder());
        if (!reportYears.contains(selectedYear)) {
            selectedYear = currentYear;
        }

        long[] monthlyTotal = new long[12];
        long[] monthlyResolved = new long[12];
        long[] monthlyPending = new long[12];
        long[] monthlyInProgress = new long[12];
        long selectedYearTotal = 0;
        long selectedYearResolved = 0;
        long selectedYearPending = 0;
        long maxMonthlyTotal = 0;

        for (Complaint item : allComplaints) {
            if (item.getCreatedAt() == null || item.getCreatedAt().getYear() != selectedYear) {
                continue;
            }
            int monthIndex = item.getCreatedAt().getMonthValue() - 1;
            monthlyTotal[monthIndex]++;
            selectedYearTotal++;
            if (item.getStatus() == ComplaintStatus.RESOLVED) {
                monthlyResolved[monthIndex]++;
                selectedYearResolved++;
            } else if (item.getStatus() == ComplaintStatus.PENDING) {
                monthlyPending[monthIndex]++;
                selectedYearPending++;
            } else if (item.getStatus() == ComplaintStatus.IN_PROGRESS) {
                monthlyInProgress[monthIndex]++;
            }
            if (monthlyTotal[monthIndex] > maxMonthlyTotal) {
                maxMonthlyTotal = monthlyTotal[monthIndex];
            }
        }

        List<MonthlyReport> monthlyReports = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            String monthLabel = Month.of(i + 1).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            double scale = maxMonthlyTotal == 0 ? 0 : 100.0 / maxMonthlyTotal;
            monthlyReports.add(new MonthlyReport(
                    monthLabel,
                    monthlyTotal[i],
                    monthlyResolved[i],
                    monthlyPending[i],
                    monthlyInProgress[i],
                    monthlyTotal[i] == 0 ? 0 : Math.max(5, monthlyTotal[i] * scale),
                    monthlyResolved[i] == 0 ? 0 : Math.max(5, monthlyResolved[i] * scale),
                    monthlyPending[i] == 0 ? 0 : Math.max(5, monthlyPending[i] * scale)
            ));
        }

        model.addAttribute("reportYears", reportYears);
        model.addAttribute("selectedReportYear", selectedYear);
        model.addAttribute("monthlyReports", monthlyReports);
        model.addAttribute("selectedYearTotal", selectedYearTotal);
        model.addAttribute("selectedYearResolved", selectedYearResolved);
        model.addAttribute("selectedYearPending", selectedYearPending);

        long totalCount =
                complaintService.getTotalComplaintCount();

        long pendingCount =
                complaintService.getPendingComplaintCount();

        long inProgressCount =
                complaintService.getInProgressComplaintCount();

        long resolvedCount =
                complaintService.getResolvedComplaintCount();

        model.addAttribute("totalCount", totalCount);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("inProgressCount", inProgressCount);
        model.addAttribute("resolvedCount", resolvedCount);

        // -------------------------------------------------
        // DONUT CHART
        // -------------------------------------------------

        String donutStyle;

        if (totalCount > 0) {

            double pendingEnd =
                    (pendingCount * 100.0) / totalCount;

            double inProgressEnd =
                    ((pendingCount + inProgressCount) * 100.0)
                    / totalCount;

            donutStyle =
                    "background: conic-gradient(" +
                    "#f59e0b 0 " + pendingEnd + "%, " +
                    "#8b5cf6 " + pendingEnd + "% " +
                    inProgressEnd + "%, " +
                    "#22c55e " + inProgressEnd + "% 100%)";

        } else {

            donutStyle =
                    "background: conic-gradient(#e5e7eb 0 100%)";
        }

        model.addAttribute("donutStyle", donutStyle);

        // -------------------------------------------------
        // TECHNICIAN OVERVIEW
        // -------------------------------------------------

        List<User> technicians =
                userRepository.findByRole(Role.TECHNICIAN);

        Map<Long, Long> technicianActiveCounts =
                new HashMap<>();

        for (User technician : technicians) {

            long pending =
                    complaintRepository
                            .countByTechnicianAndStatus(
                                    technician,
                                    ComplaintStatus.PENDING
                            );

            long inProgress =
                    complaintRepository
                            .countByTechnicianAndStatus(
                                    technician,
                                    ComplaintStatus.IN_PROGRESS
                            );

            technicianActiveCounts.put(
                    technician.getId(),
                    pending + inProgress
            );
        }

        model.addAttribute("technicians", technicians);
        model.addAttribute(
                "technicianActiveCounts",
                technicianActiveCounts
        );


        // -------------------------------------------------
        // STUDENT & TECHNICIAN LOGIN MONITOR
        // -------------------------------------------------
        List<UserActivityService.UserLoginSummary> studentLoginHistory =
                userActivityService.getSummaries(Role.STUDENT);
        List<UserActivityService.UserLoginSummary> technicianLoginHistory =
                userActivityService.getSummaries(Role.TECHNICIAN);

        long registeredStudentCount = studentLoginHistory.size();
        long registeredTechnicianCount = technicianLoginHistory.size();
        long onlineStudentCount = studentLoginHistory.stream()
                .filter(UserActivityService.UserLoginSummary::isOnline).count();
        long onlineTechnicianCount = technicianLoginHistory.stream()
                .filter(UserActivityService.UserLoginSummary::isOnline).count();
        long studentTotalLogins = studentLoginHistory.stream()
                .mapToLong(UserActivityService.UserLoginSummary::getTotalLogins).sum();
        long technicianTotalLogins = technicianLoginHistory.stream()
                .mapToLong(UserActivityService.UserLoginSummary::getTotalLogins).sum();

        model.addAttribute("registeredStudentCount", registeredStudentCount);
        model.addAttribute("registeredTechnicianCount", registeredTechnicianCount);
        model.addAttribute("onlineStudentCount", onlineStudentCount);
        model.addAttribute("onlineTechnicianCount", onlineTechnicianCount);
        model.addAttribute("offlineStudentCount", Math.max(0, registeredStudentCount - onlineStudentCount));
        model.addAttribute("offlineTechnicianCount", Math.max(0, registeredTechnicianCount - onlineTechnicianCount));
        model.addAttribute("studentTotalLogins", studentTotalLogins);
        model.addAttribute("technicianTotalLogins", technicianTotalLogins);
        model.addAttribute("studentLoginHistory", studentLoginHistory);
        model.addAttribute("technicianLoginHistory", technicianLoginHistory);

        return "admin/dashboard";
    }

    // =====================================================
    // FULL ADMIN ANALYTICS PAGE
    // =====================================================



    // =====================================================
    // SEPARATE STUDENT LOGIN ACTIVITY PAGE (ADMIN ONLY BY SECURITY CONFIG)
    // =====================================================
    @GetMapping("/admin/student-activity")
    public String studentLoginActivity(Model model) {
        List<UserActivityService.UserLoginSummary> summaries =
                userActivityService.getSummaries(Role.STUDENT);
        long online = summaries.stream()
                .filter(UserActivityService.UserLoginSummary::isOnline).count();
        long totalLogins = summaries.stream()
                .mapToLong(UserActivityService.UserLoginSummary::getTotalLogins).sum();

        model.addAttribute("loginHistory", summaries);
        model.addAttribute("registeredCount", summaries.size());
        model.addAttribute("onlineCount", online);
        model.addAttribute("offlineCount", Math.max(0, summaries.size() - online));
        model.addAttribute("totalLogins", totalLogins);
        return "admin/student";
    }

    // =====================================================
    // SEPARATE TECHNICIAN LOGIN ACTIVITY PAGE
    // =====================================================
    @GetMapping("/admin/technician-activity")
    public String technicianLoginActivity(Model model) {
        List<UserActivityService.UserLoginSummary> summaries =
                userActivityService.getSummaries(Role.TECHNICIAN);
        long online = summaries.stream()
                .filter(UserActivityService.UserLoginSummary::isOnline).count();
        long totalLogins = summaries.stream()
                .mapToLong(UserActivityService.UserLoginSummary::getTotalLogins).sum();

        model.addAttribute("loginHistory", summaries);
        model.addAttribute("registeredCount", summaries.size());
        model.addAttribute("onlineCount", online);
        model.addAttribute("offlineCount", Math.max(0, summaries.size() - online));
        model.addAttribute("totalLogins", totalLogins);
        return "admin/technician";
    }

    // =====================================================
    // USER ACTIVITY HEARTBEAT
    // =====================================================
    @GetMapping("/activity/heartbeat")
    @ResponseBody
    public String activityHeartbeat(Principal principal, HttpServletRequest request) {
        if (principal != null) {
            var session = request.getSession(false);
            if (session != null) {
                userActivityService.recordActivity(principal.getName(), session.getId());
            }
        }
        return "OK";
    }

    @GetMapping("/admin/analytics")
    public String adminAnalytics(
            @RequestParam(value = "year", required = false) Integer year,
            Model model) {

        // Reuse the existing admin calculations without changing
        // the existing student/admin/staff/technician routes.
        adminDashboard(year, model);

        int selectedYear = ((Number) model.getAttribute("selectedReportYear")).intValue();
        long total = ((Number) model.getAttribute("selectedYearTotal")).longValue();
        long resolved = ((Number) model.getAttribute("selectedYearResolved")).longValue();
        long pending = ((Number) model.getAttribute("selectedYearPending")).longValue();

        long inProgress = 0;
        Object monthlyObject = model.getAttribute("monthlyReports");
        if (monthlyObject instanceof List<?>) {
            for (Object row : (List<?>) monthlyObject) {
                if (row instanceof MonthlyReport) {
                    inProgress += ((MonthlyReport) row).getInProgress();
                }
            }
        }

        model.addAttribute("selectedYearInProgress", inProgress);

        double pendingEnd = total == 0 ? 0 : pending * 100.0 / total;
        double progressEnd = total == 0 ? 0 : (pending + inProgress) * 100.0 / total;

        String donutStyle;
        if (total == 0) {
            donutStyle = "background: conic-gradient(#e5e7eb 0 100%)";
        } else {
            donutStyle = "background: conic-gradient(" +
                    "#f59e0b 0 " + pendingEnd + "%, " +
                    "#8b5cf6 " + pendingEnd + "% " + progressEnd + "%, " +
                    "#22c55e " + progressEnd + "% 100%)";
        }
        model.addAttribute("analyticsDonutStyle", donutStyle);
        model.addAttribute("overviewDonutStyle", donutStyle);

        List<Complaint> yearComplaints = new ArrayList<>();
        for (Complaint item : complaintService.getAllComplaints()) {
            if (item.getCreatedAt() != null
                    && item.getCreatedAt().getYear() == selectedYear) {
                yearComplaints.add(item);
            }
        }

        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        Map<String, Long> locationCounts = new LinkedHashMap<>();
        Map<String, Long> priorityCounts = new LinkedHashMap<>();
        Map<Long, TechnicianPerformance> technicianMap = new LinkedHashMap<>();

        for (Complaint item : yearComplaints) {
            String category = item.getCategory() == null
                    ? "Uncategorized"
                    : String.valueOf(item.getCategory()).replace('_', ' ');

            String location = item.getLocation() == null
                    || item.getLocation().trim().isEmpty()
                    ? "Location not specified"
                    : item.getLocation().trim();

            String priority = item.getPriority() == null
                    ? "Not specified"
                    : String.valueOf(item.getPriority()).replace('_', ' ');

            categoryCounts.put(category, categoryCounts.getOrDefault(category, 0L) + 1);
            locationCounts.put(location, locationCounts.getOrDefault(location, 0L) + 1);
            priorityCounts.put(priority, priorityCounts.getOrDefault(priority, 0L) + 1);

            User technician = item.getTechnician();
            if (technician != null) {
                TechnicianPerformance stats = technicianMap.get(technician.getId());
                if (stats == null) {
                    stats = new TechnicianPerformance(
                            technician.getId(), technician.getFullName());
                    technicianMap.put(technician.getId(), stats);
                }
                stats.addComplaint(item.getStatus());
            }
        }

        model.addAttribute("categoryReports", toBreakdown(categoryCounts, yearComplaints.size()));
        model.addAttribute("locationReports", toBreakdown(locationCounts, yearComplaints.size()));
        model.addAttribute("priorityReports", toBreakdown(priorityCounts, yearComplaints.size()));

        List<TechnicianPerformance> technicianPerformance =
                new ArrayList<>(technicianMap.values());
        technicianPerformance.sort(
                (a, b) -> Long.compare(b.getAssigned(), a.getAssigned()));

        model.addAttribute("technicianPerformance", technicianPerformance);
        model.addAttribute("assignedYearCount", technicianPerformance.stream()
                .mapToLong(TechnicianPerformance::getAssigned).sum());
        model.addAttribute("unassignedYearCount", yearComplaints.stream()
                .filter(c -> c.getTechnician() == null).count());

        return "admin/analytics";
    }

    private List<AnalyticsBreakdown> toBreakdown(
            Map<String, Long> counts, long total) {

        List<AnalyticsBreakdown> rows = new ArrayList<>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            long count = entry.getValue();
            int percentage = total == 0 ? 0
                    : (int) Math.round(count * 100.0 / total);
            rows.add(new AnalyticsBreakdown(entry.getKey(), count, percentage));
        }
        rows.sort((a, b) -> Long.compare(b.getCount(), a.getCount()));
        return rows;
    }

    public static class AnalyticsBreakdown {
        private final String label;
        private final long count;
        private final int percentage;

        public AnalyticsBreakdown(String label, long count, int percentage) {
            this.label = label;
            this.count = count;
            this.percentage = percentage;
        }

        public String getLabel() { return label; }
        public long getCount() { return count; }
        public int getPercentage() { return percentage; }
    }

    public static class TechnicianPerformance {
        private final Long technicianId;
        private final String name;
        private long assigned;
        private long resolved;
        private long pending;
        private long inProgress;

        public TechnicianPerformance(Long technicianId, String name) {
            this.technicianId = technicianId;
            this.name = name;
        }

        public void addComplaint(ComplaintStatus status) {
            assigned++;
            if (status == ComplaintStatus.RESOLVED) {
                resolved++;
            } else if (status == ComplaintStatus.PENDING) {
                pending++;
            } else if (status == ComplaintStatus.IN_PROGRESS) {
                inProgress++;
            }
        }

        public Long getTechnicianId() { return technicianId; }
        public String getName() { return name; }
        public long getAssigned() { return assigned; }
        public long getResolved() { return resolved; }
        public long getPending() { return pending; }
        public long getInProgress() { return inProgress; }

        public int getCompletionPercent() {
            return assigned == 0 ? 0
                    : (int) Math.round(resolved * 100.0 / assigned);
        }
    }

    // =====================================================
    // =====================================================
    // STAFF DASHBOARD
    // =====================================================

    @GetMapping("/staff/dashboard")
    public String staffDashboard() {
        return "staff/dashboard";
    }

    // =====================================================
    // TECHNICIAN DASHBOARD
    // =====================================================

    @GetMapping("/technician/dashboard")
    public String technicianDashboard(
            Principal principal,
            Model model) {

        String email = principal.getName();

        model.addAttribute(
                "complaints",
                complaintService.getTechnicianComplaints(email)
        );

        model.addAttribute(
                "totalCount",
                complaintService.countTechnicianComplaints(email)
        );

        model.addAttribute(
                "pendingCount",
                complaintService.countTechnicianByStatus(
                        email,
                        ComplaintStatus.PENDING
                )
        );

        model.addAttribute(
                "inProgressCount",
                complaintService.countTechnicianByStatus(
                        email,
                        ComplaintStatus.IN_PROGRESS
                )
        );

        model.addAttribute(
                "resolvedCount",
                complaintService.countTechnicianByStatus(
                        email,
                        ComplaintStatus.RESOLVED
                )
        );

        User technician = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Technician not found"));
        model.addAttribute("technician", technician);
        model.addAttribute("maintenanceTasks",
                maintenanceTaskRepository.findByTechnicianOrderByCreatedAtDesc(technician));

        return "technician/dashboard";
    }
    // Chart row model used by admin/dashboard.html
    public static class MonthlyReport {
        private final String monthLabel;
        private final long total;
        private final long resolved;
        private final long pending;
        private final long inProgress;
        private final double totalHeight;
        private final double resolvedHeight;
        private final double pendingHeight;

        public MonthlyReport(String monthLabel, long total, long resolved,
                long pending, long inProgress, double totalHeight,
                double resolvedHeight, double pendingHeight) {
            this.monthLabel = monthLabel;
            this.total = total;
            this.resolved = resolved;
            this.pending = pending;
            this.inProgress = inProgress;
            this.totalHeight = totalHeight;
            this.resolvedHeight = resolvedHeight;
            this.pendingHeight = pendingHeight;
        }

        public String getMonthLabel() { return monthLabel; }
        public long getTotal() { return total; }
        public long getResolved() { return resolved; }
        public long getPending() { return pending; }
        public long getInProgress() { return inProgress; }
        public double getTotalHeight() { return totalHeight; }
        public double getResolvedHeight() { return resolvedHeight; }
        public double getPendingHeight() { return pendingHeight; }
    }

}
