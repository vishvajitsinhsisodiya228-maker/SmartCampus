package com.smartcampus.controller;

import java.time.Month;
import java.time.Year;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.smartcampus.entity.Complaint;
import com.smartcampus.entity.ComplaintStatus;
import com.smartcampus.repository.ComplaintRepository;

@Controller
public class HomeController {
    private final ComplaintRepository complaintRepository;

    public HomeController(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Complaint> complaints = complaintRepository.findAllByOrderByCreatedAtDesc();
        int currentYear = Year.now().getValue();
        long pending = 0, inProgress = 0, resolved = 0;
        long[] monthlyCreated = new long[12];
        long[] monthlyResolved = new long[12];
        Map<String, Long> categories = new LinkedHashMap<>();
        for (String category : new String[]{"ELECTRICAL", "PLUMBING", "CLEANING", "FURNITURE", "INTERNET", "OTHER"}) categories.put(category, 0L);
        Map<String, Long> priorities = new LinkedHashMap<>();
        Map<Long, TechnicianStats> technicianStats = new LinkedHashMap<>();
        for (String priority : new String[]{"URGENT", "HIGH", "MEDIUM", "LOW"}) priorities.put(priority, 0L);

        for (Complaint complaint : complaints) {
            ComplaintStatus status = complaint.getStatus();
            if (complaint.getCreatedAt() != null && complaint.getCreatedAt().getYear() == currentYear
                    && complaint.getTechnician() != null) {
                var technician = complaint.getTechnician();
                TechnicianStats stats = technicianStats.computeIfAbsent(
                        technician.getId(), id -> new TechnicianStats(technician.getFullName()));
                stats.add(status);
            }
            if (status == ComplaintStatus.PENDING) pending++;
            else if (status == ComplaintStatus.IN_PROGRESS) inProgress++;
            else if (status == ComplaintStatus.RESOLVED) resolved++;

            if (complaint.getCreatedAt() != null && complaint.getCreatedAt().getYear() == currentYear) {
                int month = complaint.getCreatedAt().getMonthValue() - 1;
                monthlyCreated[month]++;
                if (status == ComplaintStatus.RESOLVED) monthlyResolved[month]++;
            }
            if (complaint.getCategory() != null) {
                String key = complaint.getCategory().toString().toUpperCase(Locale.ROOT);
                categories.putIfAbsent(key, 0L);
                categories.put(key, categories.get(key) + 1L);
            }
            if (complaint.getPriority() != null) {
                String key = complaint.getPriority().toString().toUpperCase(Locale.ROOT);
                priorities.putIfAbsent(key, 0L);
                priorities.put(key, priorities.get(key) + 1L);
            }
        }

        List<String> monthLabels = new ArrayList<>();
        for (int i = 1; i <= 12; i++) monthLabels.add(Month.of(i).getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        model.addAttribute("analyticsTotal", complaints.size());
        model.addAttribute("analyticsPending", pending);
        model.addAttribute("analyticsInProgress", inProgress);
        model.addAttribute("analyticsResolved", resolved);
        model.addAttribute("analyticsYear", currentYear);
        model.addAttribute("analyticsMonthLabels", monthLabels);
        model.addAttribute("analyticsMonthlyCreated", monthlyCreated);
        model.addAttribute("analyticsMonthlyResolved", monthlyResolved);
        model.addAttribute("analyticsStatusLabels", List.of("Pending", "In Progress", "Resolved"));
        model.addAttribute("analyticsStatusValues", List.of(pending, inProgress, resolved));
        model.addAttribute("analyticsCategoryLabels", displayLabels(categories));
        model.addAttribute("analyticsCategoryValues", new ArrayList<>(categories.values()));
        model.addAttribute("analyticsPriorityLabels", displayLabels(priorities));
        model.addAttribute("analyticsPriorityValues", new ArrayList<>(priorities.values()));
        List<TechnicianStats> techRows = new ArrayList<>(technicianStats.values());
        techRows.sort((a, b) -> Long.compare(b.getAssigned(), a.getAssigned()));
        model.addAttribute("analyticsTechnicianLabels", techRows.stream().map(TechnicianStats::getName).toList());
        model.addAttribute("analyticsTechnicianAssigned", techRows.stream().map(TechnicianStats::getAssigned).toList());
        model.addAttribute("analyticsTechnicianResolved", techRows.stream().map(TechnicianStats::getResolved).toList());
        return "index";
    }

    private static class TechnicianStats {
        private final String name;
        private long assigned;
        private long resolved;
        TechnicianStats(String name) { this.name = name == null || name.isBlank() ? "Technician" : name; }
        void add(ComplaintStatus status) {
            assigned++;
            if (status == ComplaintStatus.RESOLVED) resolved++;
        }
        public String getName() { return name; }
        public long getAssigned() { return assigned; }
        public long getResolved() { return resolved; }
    }

    private List<String> displayLabels(Map<String, Long> counts) {
        List<String> labels = new ArrayList<>();
        for (String key : counts.keySet()) {
            String[] words = key.toLowerCase(Locale.ROOT).replace('_', ' ').split("\\s+");
            StringBuilder label = new StringBuilder();
            for (String word : words) {
                if (word.isEmpty()) continue;
                if (label.length() > 0) label.append(' ');
                label.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
            labels.add(label.toString());
        }
        return labels;
    }
}
