package com.smartcampus.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartcampus.entity.LoginHistory;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.User;
import com.smartcampus.repository.LoginHistoryRepository;
import com.smartcampus.repository.UserRepository;

@Service
public class UserActivityService {

    private static final long ONLINE_MINUTES = 2;

    private final LoginHistoryRepository loginHistoryRepository;
    private final UserRepository userRepository;

    public UserActivityService(
            LoginHistoryRepository loginHistoryRepository,
            UserRepository userRepository) {

        this.loginHistoryRepository = loginHistoryRepository;
        this.userRepository = userRepository;
    }

    /*
     * Called after a user is authenticated and on subsequent
     * requests/heartbeats for the same HTTP session.
     */
    @Transactional
    public void recordActivity(String email, String sessionId) {

        if (email == null || email.isBlank()
                || sessionId == null || sessionId.isBlank()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        Optional<LoginHistory> existing =
                loginHistoryRepository.findBySessionId(sessionId);

        if (existing.isPresent()) {
            LoginHistory history = existing.get();
            history.setLastSeenAt(now);
            loginHistoryRepository.save(history);
            return;
        }

        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return;
        }

        User user = userOptional.get();

        LoginHistory history = new LoginHistory();
        history.setUserEmail(user.getEmail());
        history.setFullName(user.getFullName());
        history.setRole(user.getRole());
        history.setSessionId(sessionId);
        history.setLoginAt(now);
        history.setLastSeenAt(now);

        loginHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<UserLoginSummary> getSummaries(Role role) {

        List<LoginHistory> histories =
                loginHistoryRepository.findAllByRoleInOrderByLoginAtDesc(
                        List.of(role));

        Map<String, UserLoginSummary> summaryMap =
                new LinkedHashMap<>();

        LocalDateTime onlineCutoff =
                LocalDateTime.now().minusMinutes(ONLINE_MINUTES);

        for (LoginHistory history : histories) {

            String key = history.getUserEmail().toLowerCase();

            UserLoginSummary summary = summaryMap.get(key);

            if (summary == null) {
                summary = new UserLoginSummary(
                        history.getUserEmail(),
                        history.getFullName(),
                        history.getRole());

                summaryMap.put(key, summary);
            }

            summary.totalLogins++;

            if (history.getLoginAt() != null
                    && (summary.lastLoginAt == null
                    || history.getLoginAt().isAfter(summary.lastLoginAt))) {
                summary.lastLoginAt = history.getLoginAt();
            }

            if (history.getLastSeenAt() != null) {

                if (summary.lastSeenAt == null
                        || history.getLastSeenAt().isAfter(summary.lastSeenAt)) {
                    summary.lastSeenAt = history.getLastSeenAt();
                }

                if (history.getLastSeenAt().isAfter(onlineCutoff)) {
                    summary.online = true;
                }
            }
        }

        return new ArrayList<>(summaryMap.values());
    }

    public static class UserLoginSummary {

        private final String email;
        private final String fullName;
        private final Role role;

        private long totalLogins;
        private LocalDateTime lastLoginAt;
        private LocalDateTime lastSeenAt;
        private boolean online;

        public UserLoginSummary(
                String email,
                String fullName,
                Role role) {
            this.email = email;
            this.fullName = fullName;
            this.role = role;
        }

        public String getEmail() {
            return email;
        }

        public String getFullName() {
            return fullName;
        }

        public Role getRole() {
            return role;
        }

        public long getTotalLogins() {
            return totalLogins;
        }

        public LocalDateTime getLastLoginAt() {
            return lastLoginAt;
        }

        public LocalDateTime getLastSeenAt() {
            return lastSeenAt;
        }

        public boolean isOnline() {
            return online;
        }
    }
}