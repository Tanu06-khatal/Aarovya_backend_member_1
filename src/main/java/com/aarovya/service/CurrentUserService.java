package com.aarovya.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.aarovya.exception.UnauthorizedException;
import com.aarovya.exception.ForbiddenException;
import com.aarovya.security.CustomUserDetails;

@Service
public class CurrentUserService {

    public CustomUserDetails getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                        instanceof CustomUserDetails)) {

            throw new UnauthorizedException(
                    "Authentication is required");
        }

        return (CustomUserDetails)
                authentication.getPrincipal();
    }

    public Long getCurrentUserId() {

        return getCurrentUser().getUserId();
    }

    public String getCurrentUserEmail() {

        return getCurrentUser().getUsername();
    }

    public List<String> getCurrentUserRoles() {

        return getCurrentUser()
                .getAuthorities()
                .stream()
                .map(authority ->
                        authority.getAuthority())
                .filter(role ->
                        role.startsWith("ROLE_"))
                .map(role -> role.substring(5))
                .toList();
    }

    public boolean hasRole(String role) {

        return getCurrentUserRoles().contains(role);
    }

    public void requireRole(String role) {

        if (!hasRole(role)) {

            throw new ForbiddenException(
                    "You do not have the required role");
        }
    }
}