package com.smartcampus.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.smartcampus.entity.Announcement;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.User;
import com.smartcampus.repository.AnnouncementRepository;
import com.smartcampus.repository.UserRepository;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            UserRepository userRepository,
            EmailService emailService,
            NotificationService notificationService) {

        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }


    // =====================================================
    // CREATE ANNOUNCEMENT
    // =====================================================

    public Announcement createAnnouncement(
            Announcement announcement) {

        if (announcement.getPublishDate() == null) {
            announcement.setPublishDate(LocalDate.now());
        }

        announcement.setPublished(true);

        Announcement savedAnnouncement =
                announcementRepository.save(announcement);


        // Send notification + email to all students
        sendAnnouncementToStudents(savedAnnouncement);


        return savedAnnouncement;
    }


    // =====================================================
    // SEND ANNOUNCEMENT TO ALL STUDENTS
    // =====================================================

    private void sendAnnouncementToStudents(
            Announcement announcement) {

        List<User> students =
                userRepository.findByRole(Role.STUDENT);


        for (User student : students) {

            try {

                // -----------------------------------------
                // SMART CAMPUS NOTIFICATION
                // -----------------------------------------

                String notificationMessage =
                        "📢 "
                        + announcement.getTitle()
                        + " - "
                        + announcement.getPriority();


                notificationService.createNotification(
                        student,
                        notificationMessage
                );


                // -----------------------------------------
                // EMAIL NOTIFICATION
                // -----------------------------------------

                emailService.sendAnnouncementEmail(
                        student.getEmail(),
                        student.getFullName(),
                        announcement
                );


            } catch (Exception e) {

                System.err.println(
                        "Unable to send announcement notification "
                        + "to student: "
                        + student.getEmail()
                );

                e.printStackTrace();
            }
        }
    }


    // =====================================================
    // GET ALL ANNOUNCEMENTS
    // =====================================================

    public List<Announcement> getAllAnnouncements() {

        return announcementRepository
                .findAllByOrderByCreatedAtDesc();
    }


    // =====================================================
    // GET PUBLISHED ANNOUNCEMENTS
    // =====================================================

    public List<Announcement> getPublishedAnnouncements() {

        return announcementRepository
                .findByPublishedTrueOrderByCreatedAtDesc();
    }


    // =====================================================
    // GET ACTIVE ANNOUNCEMENTS
    // =====================================================

    public List<Announcement> getActiveAnnouncements() {

        LocalDate today =
                LocalDate.now();

        return announcementRepository
                .findByPublishedTrueAndPublishDateLessThanEqualAndExpiryDateGreaterThanEqualOrderByCreatedAtDesc(
                        today,
                        today
                );
    }


    // =====================================================
    // GET DEPARTMENT ANNOUNCEMENTS
    // =====================================================

    public List<Announcement> getDepartmentAnnouncements(
            String department) {

        return announcementRepository
                .findByPublishedTrueAndDepartmentOrderByCreatedAtDesc(
                        department
                );
    }


    // =====================================================
    // GET ANNOUNCEMENT BY ID
    // =====================================================

    public Announcement getAnnouncementById(
            Long id) {

        return announcementRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Announcement not found with ID: "
                                + id
                        )
                );
    }


    // =====================================================
    // UPDATE ANNOUNCEMENT
    // =====================================================

    public Announcement updateAnnouncement(
            Long id,
            Announcement updatedAnnouncement) {

        Announcement existing =
                getAnnouncementById(id);


        existing.setTitle(
                updatedAnnouncement.getTitle()
        );

        existing.setReason(
                updatedAnnouncement.getReason()
        );

        existing.setDescription(
                updatedAnnouncement.getDescription()
        );

        existing.setDepartment(
                updatedAnnouncement.getDepartment()
        );

        existing.setClassDivision(
                updatedAnnouncement.getClassDivision()
        );

        existing.setType(
                updatedAnnouncement.getType()
        );

        existing.setPriority(
                updatedAnnouncement.getPriority()
        );

        existing.setPublishDate(
                updatedAnnouncement.getPublishDate()
        );

        existing.setExpiryDate(
                updatedAnnouncement.getExpiryDate()
        );

        existing.setPublished(
                updatedAnnouncement.isPublished()
        );


        return announcementRepository.save(existing);
    }


    // =====================================================
    // UPDATE PUBLISHED STATUS
    // =====================================================

    public void updatePublishedStatus(
            Long id,
            boolean published) {

        Announcement announcement =
                getAnnouncementById(id);


        boolean wasPublished =
                announcement.isPublished();


        announcement.setPublished(
                published
        );


        Announcement savedAnnouncement =
                announcementRepository.save(
                        announcement
                );


        /*
         * Send notification + email only when
         * announcement changes from:
         *
         * UNPUBLISHED → PUBLISHED
         *
         * This prevents duplicate emails when
         * an already published announcement is
         * edited or toggled unnecessarily.
         */

        if (!wasPublished && published) {

            sendAnnouncementToStudents(
                    savedAnnouncement
            );
        }
    }


    // =====================================================
    // DELETE ANNOUNCEMENT
    // =====================================================

    public void deleteAnnouncement(
            Long id) {

        if (!announcementRepository.existsById(id)) {

            throw new RuntimeException(
                    "Announcement not found with ID: "
                    + id
            );
        }


        announcementRepository.deleteById(id);
    }


    // =====================================================
    // COUNT PUBLISHED ANNOUNCEMENTS
    // =====================================================

    public long getPublishedAnnouncementCount() {

        return announcementRepository
                .countByPublishedTrue();
    }
}