package com.smartcampus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.smartcampus.entity.Language;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.User;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.EmailService;
import com.smartcampus.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;

    private final UserRepository userRepository;

    private final EmailService emailService;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public AuthController(
            UserService userService,
            UserRepository userRepository,
            EmailService emailService) {

        this.userService = userService;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }


    // =====================================================
    // LOGIN PAGE
    // =====================================================

    @GetMapping("/login")
    public String login() {

        return "login";
    }


    // =====================================================
    // SIGNUP PAGE
    // =====================================================

    @GetMapping("/signup")
    public String signup(Model model) {

        addSignupOptions(model);

        return "signup";
    }


    // =====================================================
    // REGISTER USER
    // =====================================================

    @PostMapping("/register")
    public String register(

            @RequestParam String fullName,

            @RequestParam String email,

            @RequestParam String password,

            @RequestParam String confirmPassword,

            @RequestParam Role role,

            @RequestParam(required = false)
            Language language,

            Model model) {


        // -------------------------------------------------
        // PASSWORD MATCH
        // -------------------------------------------------

        if (!password.equals(confirmPassword)) {

            model.addAttribute(
                    "error",
                    "Passwords do not match."
            );

            addSignupOptions(model);

            return "signup";
        }


        // -------------------------------------------------
        // PASSWORD VALIDATION
        // -------------------------------------------------

        if (!isStrongPassword(password)) {

            model.addAttribute(
                    "error",
                    "Password must contain at least 8 characters, "
                    + "one uppercase letter, one lowercase letter, "
                    + "one number and one special character."
            );

            addSignupOptions(model);

            return "signup";
        }


        // -------------------------------------------------
        // SECURITY: PUBLIC SIGNUP ROLE VALIDATION
        // Only STUDENT and TECHNICIAN can register publicly.
        // ADMIN and STAFF accounts must be provisioned securely.
        // -------------------------------------------------

        if (role != Role.STUDENT && role != Role.TECHNICIAN) {

            model.addAttribute(
                    "error",
                    "Invalid account type. Please select Student or Technician."
            );

            addSignupOptions(model);

            return "signup";
        }


        // -------------------------------------------------
        // STAFF LANGUAGE
        // -------------------------------------------------

        if (role == Role.STAFF && language == null) {

            model.addAttribute(
                    "error",
                    "Please select your preferred language."
            );

            addSignupOptions(model);

            return "signup";
        }


        // -------------------------------------------------
        // STUDENT / TECHNICIAN LANGUAGE
        // -------------------------------------------------

        if (role != Role.STAFF) {

            language = null;
        }


        // -------------------------------------------------
        // REGISTER
        // -------------------------------------------------

        try {

            User user =
                    userService.registerUser(
                            fullName,
                            email,
                            password,
                            role,
                            language
                    );


            // -------------------------------------------------
            // SEND VERIFICATION EMAIL
            // -------------------------------------------------

            emailService.sendVerificationEmail(
                    user.getEmail(),
                    user.getVerificationToken()
            );


            System.out.println(
                    "======================================"
            );

            System.out.println(
                    "USER REGISTERED SUCCESSFULLY"
            );

            System.out.println(
                    "Verification email sent to: "
                    + user.getEmail()
            );

            System.out.println(
                    "======================================"
            );


            return "redirect:/login?registered=true";


        } catch (RuntimeException e) {

            model.addAttribute(
                    "error",
                    "Registration failed: " + e.getMessage()
            );

            addSignupOptions(model);

            return "signup";
        }
    }


    // =====================================================
    // EMAIL VERIFICATION
    // =====================================================

    @GetMapping("/verify")
    public String verifyEmail(
            @RequestParam String token,
            Model model) {


        boolean verified =
                userService.verifyEmail(token);


        if (verified) {

            model.addAttribute(
                    "message",
                    "Email verified successfully. "
                    + "You can login now."
            );

        } else {

            model.addAttribute(
                    "error",
                    "Invalid or expired verification link."
            );
        }


        return "login";
    }


    // =====================================================
    // FORGOT PASSWORD PAGE
    // =====================================================

    @GetMapping("/forgot-password")
    public String forgotPassword() {

        return "forgot-password";
    }


    // =====================================================
    // FORGOT PASSWORD - SEND EMAIL
    // =====================================================

    @PostMapping("/forgot-password")
    public String processForgotPassword(

            @RequestParam String email,

            Model model) {


        email = email.trim().toLowerCase();


        // -------------------------------------------------
        // CREATE RESET TOKEN
        // -------------------------------------------------

        String resetToken =
                userService.createResetToken(email);


        // -------------------------------------------------
        // EMAIL NOT FOUND
        // -------------------------------------------------

        if (resetToken == null) {

            model.addAttribute(
                    "error",
                    "No account found with this email address."
            );

            return "forgot-password";
        }


        // -------------------------------------------------
        // SEND RESET EMAIL
        // -------------------------------------------------

        try {

            emailService.sendPasswordResetEmail(
                    email,
                    resetToken
            );


            model.addAttribute(
                    "message",
                    "Password reset link has been sent "
                    + "to your registered email."
            );


        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Unable to send reset email. "
                    + "Please try again later."
            );

            System.out.println(
                    "Email sending error: "
                    + e.getMessage()
            );
        }


        return "forgot-password";
    }


    // =====================================================
    // RESET PASSWORD PAGE
    // =====================================================

    @GetMapping("/reset-password")
    public String resetPassword(
            @RequestParam String token,
            Model model) {


        User user =
                userRepository
                        .findByResetToken(token)
                        .orElse(null);


        if (user == null) {

            model.addAttribute(
                    "error",
                    "Invalid or expired reset link."
            );

            return "login";
        }


        model.addAttribute(
                "token",
                token
        );


        return "reset-password";
    }


    // =====================================================
    // RESET PASSWORD - SUBMIT
    // =====================================================

    @PostMapping("/reset-password")
    public String processResetPassword(

            @RequestParam String token,

            @RequestParam String password,

            @RequestParam String confirmPassword,

            Model model) {


        // -------------------------------------------------
        // PASSWORD MATCH
        // -------------------------------------------------

        if (!password.equals(confirmPassword)) {

            model.addAttribute(
                    "error",
                    "Passwords do not match."
            );

            model.addAttribute(
                    "token",
                    token
            );

            return "reset-password";
        }


        // -------------------------------------------------
        // PASSWORD VALIDATION
        // -------------------------------------------------

        if (!isStrongPassword(password)) {

            model.addAttribute(
                    "error",
                    "Password must contain at least 8 characters, "
                    + "one uppercase letter, one lowercase letter, "
                    + "one number and one special character."
            );

            model.addAttribute(
                    "token",
                    token
            );

            return "reset-password";
        }


        // -------------------------------------------------
        // RESET PASSWORD
        // -------------------------------------------------

        boolean reset =
                userService.resetPassword(
                        token,
                        password
                );


        if (!reset) {

            model.addAttribute(
                    "error",
                    "Invalid or expired reset link."
            );

            return "login";
        }


        // -------------------------------------------------
        // SUCCESS
        // -------------------------------------------------

        return "redirect:/login?reset=true";
    }


    // =====================================================
    // PASSWORD VALIDATION
    // =====================================================

    private boolean isStrongPassword(String password) {

        if (password == null || password.length() < 8) {

            return false;
        }


        boolean hasUppercase =
                password.matches(".*[A-Z].*");


        boolean hasLowercase =
                password.matches(".*[a-z].*");


        boolean hasNumber =
                password.matches(".*[0-9].*");


        boolean hasSpecialCharacter =
                password.matches(".*[^a-zA-Z0-9].*");


        return hasUppercase
                && hasLowercase
                && hasNumber
                && hasSpecialCharacter;
    }


    // =====================================================
    // SIGNUP OPTIONS
    // =====================================================

    private void addSignupOptions(Model model) {

        model.addAttribute(
                "languages",
                Language.values()
        );

        model.addAttribute(
                "roles",
                new Role[] {
                        Role.STUDENT,
                        Role.TECHNICIAN
                }
        );
    }
}