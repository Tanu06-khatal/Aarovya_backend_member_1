package com.aarovya.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aarovya.entity.Role;
import com.aarovya.enums.RoleName;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByRoleName(RoleName roleName);
}