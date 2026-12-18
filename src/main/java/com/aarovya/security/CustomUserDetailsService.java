
package com.aarovya.security;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.entity.User;
import com.aarovya.entity.UserRole;
import com.aarovya.repository.UserRepository;
import com.aarovya.repository.RoleRepository;
import com.aarovya.repository.UserRoleRepository;

@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    public CustomUserDetailsService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {

        User user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                            "User not found"));

        return buildUserDetails(user);
    }

    public CustomUserDetails loadUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                            "User not found"));

        return buildUserDetails(user);
    }

    private CustomUserDetails buildUserDetails(User user) {

        List<Long> roleIds = userRoleRepository
                .findByUserId(user.getUserId())
                .stream()
                .map(UserRole::getRoleId)
                .toList();

        List<String> roles = roleRepository
                .findAllById(roleIds)
                .stream()
                .map(role -> role.getRoleName().name())
                .toList();

        if (roles.isEmpty() || roles.size() != roleIds.size()) {
            throw new UsernameNotFoundException(
                    "Valid user roles not found");
        }

        return new CustomUserDetails(user, roles);
    }
}
