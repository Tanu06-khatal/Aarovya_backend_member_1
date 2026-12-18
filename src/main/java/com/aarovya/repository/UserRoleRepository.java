package com.aarovya.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.UserRole;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserId(Long userId);

    boolean existsByUserIdAndRoleId(
            Long userId, Long roleId);
}