package com.smartcampus.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcampus.entity.Announcement;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    // All announcements - newest first
    List<Announcement> findAllByOrderByCreatedAtDesc();

    // Published announcements - newest first
    List<Announcement> findByPublishedTrueOrderByCreatedAtDesc();

    // Currently active announcements
    List<Announcement> findByPublishedTrueAndPublishDateLessThanEqualAndExpiryDateGreaterThanEqualOrderByCreatedAtDesc(
            LocalDate today1,
            LocalDate today2
    );

    // Published announcements for a specific department
    List<Announcement> findByPublishedTrueAndDepartmentOrderByCreatedAtDesc(
            String department
    );

    // Count published announcements
    long countByPublishedTrue();
}