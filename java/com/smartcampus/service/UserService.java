package com.smartcampus.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.smartcampus.entity.Language;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.User;
import com.smartcampus.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    // =====================================================
    // REGISTER USER
    // =====================================================

    public User registerUser(
            String fullName,
            String email,
            String password,
            Role role,
            Language language) {

        // Normalize email
        email = email.trim().toLowerCase();


        // =================================================
        // CHECK DUPLICATE EMAIL
        // =================================================

        if (userRepository.existsByEmail(email)) {

            throw new RuntimeException(
                    "This email is already registered."
            );
        }


        // =================================================
        // CREATE USER
        // =================================================

        User user = new User();

        user.setFullName(fullName.trim());

        user.setEmail(email);


        // =================================================
        // ENCRYPT PASSWORD USING BCrypt
        // =================================================

        user.setPassword(
                passwordEncoder.encode(password)
        );


        // =================================================
        // USER DETAILS
        // =================================================

        user.setRole(role);

        user.setLanguage(language);

        user.setVerified(false);


        // =================================================
        // EMAIL VERIFICATION TOKEN
        // =================================================

        user.setVerificationToken(
                UUID.randomUUID().toString()
        );


        // =================================================
        // SAVE USER
        // =================================================

        return userRepository.save(user);
    }


    // =====================================================
    // VERIFY EMAIL
    // =====================================================

    public boolean verifyEmail(String token) {

        if (token == null || token.isBlank()) {

            return false;
        }


        Optional<User> result =
                userRepository.findByVerificationToken(token);


        if (result.isEmpty()) {

            return false;
        }


        User user = result.get();


        user.setVerified(true);

        user.setVerificationToken(null);


        userRepository.save(user);


        return true;
    }


    // =====================================================
    // FORGOT PASSWORD
    // =====================================================

    public String createResetToken(String email) {

        if (email == null || email.isBlank()) {

            return null;
        }


        email = email.trim().toLowerCase();


        Optional<User> result =
                userRepository.findByEmail(email);


        if (result.isEmpty()) {

            return null;
        }


        User user = result.get();


        // =================================================
        // GENERATE RESET TOKEN
        // =================================================

        String resetToken =
                UUID.randomUUID().toString();


        user.setResetToken(resetToken);


        userRepository.save(user);


        return resetToken;
    }


    // =====================================================
    // FIND USER BY RESET TOKEN
    // =====================================================

    public Optional<User> findByResetToken(String token) {

        if (token == null || token.isBlank()) {

            return Optional.empty();
        }


        return userRepository.findByResetToken(token);
    }


    // =====================================================
    // RESET PASSWORD
    // =====================================================

    public boolean resetPassword(
            String token,
            String newPassword) {


        if (token == null || token.isBlank()) {

            return false;
        }


        if (newPassword == null || newPassword.isBlank()) {

            return false;
        }


        // =================================================
        // FIND USER
        // =================================================

        Optional<User> result =
                userRepository.findByResetToken(token);


        if (result.isEmpty()) {

            return false;
        }


        User user = result.get();


        // =================================================
        // ENCRYPT NEW PASSWORD USING BCrypt
        // =================================================

        user.setPassword(
                passwordEncoder.encode(newPassword)
        );


        // =================================================
        // REMOVE USED RESET TOKEN
        // =================================================

        user.setResetToken(null);


        // =================================================
        // SAVE UPDATED USER
        // =================================================

        userRepository.save(user);


        return true;
    }
}