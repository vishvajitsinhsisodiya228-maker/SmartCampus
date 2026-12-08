package com.smartcampus.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartcampus.entity.LoginHistory;
import com.smartcampus.entity.Role;

public interface LoginHistoryRepository
        extends JpaRepository<LoginHistory, Long> {

    Optional<LoginHistory> findBySessionId(String sessionId);

    List<LoginHistory> findAllByRoleInOrderByLoginAtDesc(
            Collection<Role> roles);
}