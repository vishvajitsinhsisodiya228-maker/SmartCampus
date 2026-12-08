package com.smartcampus.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.smartcampus.entity.User;
import com.smartcampus.repository.UserRepository;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {


    private final UserRepository userRepository;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public CustomUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }


    // =====================================================
    // LOAD USER BY EMAIL
    // =====================================================

    @Override
    public UserDetails loadUserByUsername(
            String email)
            throws UsernameNotFoundException {


        // -------------------------------------------------
        // NORMALIZE EMAIL
        // -------------------------------------------------

        if (email == null || email.isBlank()) {

            throw new UsernameNotFoundException(
                    "Email cannot be empty."
            );
        }


        String normalizedEmail =
                email.trim().toLowerCase();


        // -------------------------------------------------
        // FIND USER
        // -------------------------------------------------

        User user =
                userRepository
                        .findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "User not found with email: "
                                        + normalizedEmail
                                )
                        );


        // -------------------------------------------------
        // SPRING SECURITY USER
        // -------------------------------------------------

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())

                // Password is already BCrypt encoded
                .password(user.getPassword())

                // STUDENT / STAFF / TECHNICIAN
                .roles(user.getRole().name())

                // User must verify email before login
                .disabled(!user.isVerified())

                .build();
    }
}