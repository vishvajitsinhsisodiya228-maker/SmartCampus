package com.smartcampus.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smartcampus.entity.Role;
import com.smartcampus.entity.User;

@Repository
public interface UserRepository
        extends JpaRepository<User, Long> {

    // =====================================================
    // CHECK DUPLICATE EMAIL
    // =====================================================

    boolean existsByEmail(String email);


    // =====================================================
    // FIND USER BY EMAIL
    // =====================================================

    Optional<User> findByEmail(String email);


    // =====================================================
    // FIND USERS BY ROLE
    // Used for Technician Assignment
    // =====================================================

    List<User> findByRole(Role role);


    // =====================================================
    // EMAIL VERIFICATION
    // =====================================================

    Optional<User> findByVerificationToken(String token);


    // =====================================================
    // FORGOT PASSWORD
    // =====================================================

    Optional<User> findByResetToken(String token);

}