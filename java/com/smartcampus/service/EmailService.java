package com.smartcampus.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.smartcampus.entity.Announcement;

@Service
public class EmailService {

    private final JavaMailSender mailSender;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }


    // =====================================================
    // COMMON EMAIL METHOD
    // =====================================================

    public void sendEmail(
            String to,
            String subject,
            String text) {

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(to);

        message.setSubject(subject);

        message.setText(text);

        mailSender.send(message);
    }


    // =====================================================
    // EMAIL VERIFICATION
    // =====================================================

    public void sendVerificationEmail(
            String email,
            String token) {

        String verificationLink =
                "http://localhost:8084/verify?token="
                + token;


        String subject =
                "Smart Campus - Verify Your Email";


        String text =
                "Hello,\n\n"
                + "Thank you for creating your Smart Campus account.\n\n"
                + "Please click the link below to verify your email address:\n\n"
                + verificationLink
                + "\n\n"
                + "After verification, you can login to your account.\n\n"
                + "If you did not create this account, "
                + "please ignore this email.\n\n"
                + "Regards,\n"
                + "Smart Campus Team";


        sendEmail(
                email,
                subject,
                text
        );
    }


    // =====================================================
    // PASSWORD RESET EMAIL
    // =====================================================

    public void sendPasswordResetEmail(
            String email,
            String token) {

        String resetLink =
                "http://localhost:8084/reset-password?token="
                + token;


        String subject =
                "Smart Campus - Reset Your Password";


        String text =
                "Hello,\n\n"
                + "We received a request to reset your "
                + "Smart Campus account password.\n\n"
                + "Click the link below to create a new password:\n\n"
                + resetLink
                + "\n\n"
                + "This link can be used to reset your password.\n\n"
                + "If you did not request a password reset, "
                + "please ignore this email.\n\n"
                + "Regards,\n"
                + "Smart Campus Team";


        sendEmail(
                email,
                subject,
                text
        );
    }


    // =====================================================
    // COMPLAINT CONFIRMATION EMAIL
    // =====================================================

    public void sendComplaintConfirmationEmail(
            String email,
            String studentName,
            Long complaintId,
            String title,
            String location) {

        String subject =
                "Smart Campus - Complaint Registered Successfully";


        String text =
                "Hello " + studentName + ",\n\n"
                + "Thank you for helping us improve our campus!\n\n"
                + "Your complaint has been successfully registered "
                + "with the Smart Campus Service Management System.\n\n"

                + "========================================\n"
                + "          COMPLAINT DETAILS\n"
                + "========================================\n\n"

                + "Complaint ID : #" + complaintId + "\n"
                + "Issue        : " + title + "\n"
                + "Location     : " + location + "\n"
                + "Status       : PENDING\n\n"

                + "Our concerned campus team will review your complaint "
                + "and take appropriate action.\n\n"

                + "Initial response/action target: within 24 hours.\n\n"

                + "Your information helps us identify and resolve "
                + "campus issues more effectively.\n\n"

                + "Thank you for taking the initiative to make our "
                + "campus better!\n\n"

                + "Regards,\n"
                + "Smart Campus Service Management Team";


        sendEmail(
                email,
                subject,
                text
        );
    }


    // =====================================================
    // COMPLAINT STATUS UPDATE EMAIL
    // =====================================================

    public void sendComplaintStatusUpdateEmail(
            String email,
            String studentName,
            Long complaintId,
            String title,
            String status) {

        String subject =
                "Smart Campus - Complaint Status Updated";


        String text =
                "Hello " + studentName + ",\n\n"

                + "Your Smart Campus complaint status has been updated.\n\n"

                + "========================================\n"
                + "          COMPLAINT STATUS UPDATE\n"
                + "========================================\n\n"

                + "Complaint ID : #" + complaintId + "\n"
                + "Issue        : " + title + "\n"
                + "New Status   : " + status + "\n\n"

                + "Please login to your Smart Campus account "
                + "to view the latest complaint details.\n\n"

                + "Thank you for your patience.\n\n"

                + "Regards,\n"
                + "Smart Campus Service Management Team";


        sendEmail(
                email,
                subject,
                text
        );
    }


    // =====================================================
    // CAMPUS ANNOUNCEMENT EMAIL
    // =====================================================

    public void sendAnnouncementEmail(
            String email,
            String studentName,
            Announcement announcement) {

        String priority =
                announcement.getPriority();


        String alertTitle;


        if ("URGENT".equalsIgnoreCase(priority)) {

            alertTitle =
                    "URGENT CAMPUS ALERT";

        } else if ("IMPORTANT".equalsIgnoreCase(priority)) {

            alertTitle =
                    "IMPORTANT CAMPUS ANNOUNCEMENT";

        } else {

            alertTitle =
                    "CAMPUS ANNOUNCEMENT";
        }


        String subject =
                "Smart Campus - " + alertTitle;


        String department =
                announcement.getDepartment() == null
                || announcement.getDepartment().isBlank()
                ? "All Departments"
                : announcement.getDepartment();


        String classDivision =
                announcement.getClassDivision() == null
                || announcement.getClassDivision().isBlank()
                ? "All Classes"
                : announcement.getClassDivision();


        String publishDate =
                announcement.getPublishDate() == null
                ? "Today"
                : announcement.getPublishDate().toString();


        String expiryDate =
                announcement.getExpiryDate() == null
                ? "No expiry date"
                : announcement.getExpiryDate().toString();


        String text =
                "Hello " + studentName + ",\n\n"

                + "==================================================\n"
                + "              " + alertTitle + "\n"
                + "==================================================\n\n"

                + "A new announcement has been published by "
                + "the Smart Campus administration.\n\n"

                + "--------------------------------------------------\n"
                + "ANNOUNCEMENT DETAILS\n"
                + "--------------------------------------------------\n\n"

                + "Title       : "
                + announcement.getTitle()
                + "\n"

                + "Reason      : "
                + announcement.getReason()
                + "\n"

                + "Type        : "
                + announcement.getType()
                + "\n"

                + "Priority    : "
                + priority
                + "\n"

                + "Department  : "
                + department
                + "\n"

                + "Class       : "
                + classDivision
                + "\n"

                + "Published   : "
                + publishDate
                + "\n"

                + "Valid Until : "
                + expiryDate
                + "\n\n"

                + "Description:\n"
                + announcement.getDescription()
                + "\n\n"

                + "--------------------------------------------------\n\n"

                + "Please login to your Smart Campus account "
                + "to view this announcement on your dashboard.\n\n"

                + "This is an automated campus notification.\n\n"

                + "Regards,\n"
                + "Smart Campus Administration Team";


        sendEmail(
                email,
                subject,
                text
        );
    }

}