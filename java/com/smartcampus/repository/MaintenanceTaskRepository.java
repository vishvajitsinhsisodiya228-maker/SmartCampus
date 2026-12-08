package com.smartcampus.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcampus.entity.MaintenanceTask;
import com.smartcampus.entity.User;

@Repository
public interface MaintenanceTaskRepository extends JpaRepository<MaintenanceTask, Long> {
    boolean existsByBuildingIgnoreCaseAndPeriodStartAndPeriodEnd(
            String building, LocalDate periodStart, LocalDate periodEnd);

    // Prevent a new task every day while the same rolling analysis window is active.
    boolean existsByBuildingIgnoreCaseAndPeriodEndGreaterThanEqual(
            String building, LocalDate windowStart);

    List<MaintenanceTask> findAllByOrderByCreatedAtDesc();

    List<MaintenanceTask> findByTechnicianOrderByCreatedAtDesc(User technician);
}
