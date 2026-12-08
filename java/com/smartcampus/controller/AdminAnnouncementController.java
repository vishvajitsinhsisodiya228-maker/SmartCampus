package com.smartcampus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartcampus.entity.Announcement;
import com.smartcampus.service.AnnouncementService;

@Controller
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AdminAnnouncementController(
            AnnouncementService announcementService) {

        this.announcementService =
                announcementService;
    }


    // =====================================================
    // VIEW ALL ANNOUNCEMENTS
    // =====================================================

    @GetMapping("/admin/announcements")
    public String showAnnouncements(Model model) {

        model.addAttribute(
                "announcements",
                announcementService.getAllAnnouncements()
        );

        return "admin/announcements";
    }


    // =====================================================
    // NEW ANNOUNCEMENT FORM
    // =====================================================

    @GetMapping("/admin/announcements/new")
    public String showNewAnnouncementForm(
            Model model) {

        model.addAttribute(
                "announcement",
                new Announcement()
        );

        return "admin/announcement-form";
    }


    // =====================================================
    // CREATE / SAVE ANNOUNCEMENT
    // =====================================================

    @PostMapping("/admin/announcements/save")
    public String createAnnouncement(
            @ModelAttribute("announcement")
            Announcement announcement,
            RedirectAttributes redirectAttributes) {

        try {

            announcementService.createAnnouncement(
                    announcement
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Announcement published successfully! "
                    + "Students have been notified by email "
                    + "and Smart Campus notification."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Announcement could not be published."
            );

            e.printStackTrace();
        }

        return "redirect:/admin/announcements";
    }


    // =====================================================
    // EDIT ANNOUNCEMENT FORM
    // =====================================================

    @GetMapping("/admin/announcements/edit/{id}")
    public String showEditAnnouncementForm(
            @PathVariable("id") Long id,
            Model model) {

        Announcement announcement =
                announcementService
                        .getAnnouncementById(id);

        model.addAttribute(
                "announcement",
                announcement
        );

        return "admin/announcement-form";
    }


    // =====================================================
    // UPDATE ANNOUNCEMENT
    // =====================================================

    @PostMapping("/admin/announcements/update/{id}")
    public String updateAnnouncement(
            @PathVariable("id") Long id,
            @ModelAttribute("announcement")
            Announcement announcement,
            RedirectAttributes redirectAttributes) {

        try {

            announcementService.updateAnnouncement(
                    id,
                    announcement
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Announcement updated successfully!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Announcement could not be updated."
            );

            e.printStackTrace();
        }

        return "redirect:/admin/announcements";
    }


    // =====================================================
    // PUBLISH / UNPUBLISH ANNOUNCEMENT
    // =====================================================

    @PostMapping("/admin/announcements/toggle/{id}")
    public String toggleAnnouncement(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {

            Announcement announcement =
                    announcementService
                            .getAnnouncementById(id);

            boolean wasPublished =
                    announcement.isPublished();

            boolean newPublishedStatus =
                    !wasPublished;

            announcementService.updatePublishedStatus(
                    id,
                    newPublishedStatus
            );

            if (newPublishedStatus) {

                redirectAttributes.addFlashAttribute(
                        "success",
                        "Announcement published successfully! "
                        + "Students have been notified by email "
                        + "and Smart Campus notification."
                );

            } else {

                redirectAttributes.addFlashAttribute(
                        "success",
                        "Announcement unpublished successfully."
                );
            }

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to change announcement status."
            );

            e.printStackTrace();
        }

        return "redirect:/admin/announcements";
    }


    // =====================================================
    // DELETE ANNOUNCEMENT
    // =====================================================

    @PostMapping("/admin/announcements/delete/{id}")
    public String deleteAnnouncement(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {

            announcementService.deleteAnnouncement(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Announcement deleted successfully!"
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Announcement could not be deleted."
            );

            e.printStackTrace();
        }

        return "redirect:/admin/announcements";
    }
}