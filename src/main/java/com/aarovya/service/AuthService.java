package com.aarovya.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aarovya.dto.RegisterRequest;
import com.aarovya.dto.RegisterResponse;
import com.aarovya.dto.LoginRequest;
import com.aarovya.dto.LoginResponse;
import com.aarovya.dto.TokenResponse;

import com.aarovya.entity.User;
import com.aarovya.entity.Role;
import com.aarovya.entity.UserRole;
import com.aarovya.entity.PatientProfile;

import com.aarovya.enums.UserStatus;
import com.aarovya.enums.RoleName;
import com.aarovya.enums.PatientStatus;
import com.aarovya.enums.AuditOutcome;

import com.aarovya.exception.BadRequestException;
import com.aarovya.exception.ConflictException;
import com.aarovya.exception.UnauthorizedException;
import com.aarovya.exception.ForbiddenException;

import com.aarovya.repository.UserRepository;
import com.aarovya.repository.RoleRepository;
import com.aarovya.repository.UserRoleRepository;
import com.aarovya.repository.PatientProfileRepository;

import com.aarovya.security.CustomUserDetails;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.LockModeType;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PatientProfileRepository patientProfileRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    private final EmailVerificationService emailVerificationService;
    private final AuthSessionService authSessionService;
    private final AuditLogService auditLogService;
    

    @PersistenceContext
    private EntityManager entityManager;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PatientProfileRepository patientProfileRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            EmailVerificationService emailVerificationService,
            AuthSessionService authSessionService,
            AuditLogService auditLogService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.emailVerificationService = emailVerificationService;
        this.authSessionService = authSessionService;
        this.auditLogService = auditLogService;
        
    }

    // 1. Register patient

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        validatePassword(request.getPassword());

        // Check whether email already exists

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new ConflictException(
                    "An account with this email already exists");
        }

        // Get patient role from database

        Role role = roleRepository
                .findByRoleName(RoleName.PATIENT)
                .orElseThrow(() ->
                    new IllegalStateException(
                            "Patient role not found"));

        Instant now = Instant.now();

        // Create user

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);

        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));

        user.setPhoneNumber(request.getPhoneNumber());
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(false);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        User savedUser = userRepository.saveAndFlush(user);

        // Assign patient role

        UserRole userRole = new UserRole();

        userRole.setUserId(savedUser.getUserId());
        userRole.setRoleId(role.getRoleId());
        userRole.setAssignedAt(now);

        userRoleRepository.save(userRole);

        // Create patient profile

        PatientProfile patient = new PatientProfile();

        patient.setUserId(savedUser.getUserId());
        patient.setFullName(savedUser.getFullName());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setPreferredLanguage("en");
        patient.setStatus(PatientStatus.ACTIVE);
        patient.setCreatedAt(now);
        patient.setUpdatedAt(now);

        PatientProfile savedPatient =
                patientProfileRepository.saveAndFlush(patient);

        // Create email verification token

        emailVerificationService
                .createVerificationChallenge(savedUser);

        // Save audit log

        auditLogService.logSuccess(
                savedUser.getUserId(),
                savedPatient.getPatientId(),
                "USER",
                savedUser.getUserId(),
                "REGISTER",
                "Patient registered successfully",
                null,
                null);

        // Return response

        return new RegisterResponse(
                savedUser.getUserId(),
                savedPatient.getPatientId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                "PATIENT",
                savedUser.isEmailVerified(),
                "Registration successful. Verify your email");
    }

    // 2. Login user

    @Transactional
    public LoginResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        String password = request.getPassword();

        if (password == null
                || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8)
                        .length > 72) {

            throw new UnauthorizedException(
                    "Invalid email or password");
        }

        // Lock user record before checking password

        User existingUser = userRepository
                .findByEmailIgnoreCase(email)
                .orElse(null);

        if (existingUser != null) {

            User lockedUser = userRepository
                    .findLockedByUserId(
                            existingUser.getUserId())
                    .orElseThrow(() ->
                        new UnauthorizedException(
                                "Account unavailable"));

            entityManager.refresh(
                    lockedUser,
                    LockModeType.PESSIMISTIC_WRITE);
        }

        Authentication authentication;

        // Check email and password

        try {

            authentication =
                    authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                password));

        } catch (AuthenticationException ex) {

            auditLogService.logFailure(
                    null,
                    null,
                    "AUTHENTICATION",
                    null,
                    "LOGIN",
                    AuditOutcome.FAILURE,
                    "Login failed",
                    null,
                    null);

            throw new UnauthorizedException(
                    "Invalid credentials or account unavailable");
        }

        CustomUserDetails user =
                (CustomUserDetails)
                        authentication.getPrincipal();

        // Get user roles

        List<String> roles = user.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .filter(role -> role.startsWith("ROLE_"))
                .map(role -> role.substring(5))
                .toList();

        // Validate account role

        if (roles.stream().noneMatch(List.of("PATIENT", "DOCTOR", "LAB", "ADMIN")::contains)) {

            throw new ForbiddenException(
                    "Invalid account role");
        }

        TokenResponse tokens =
                authSessionService.createSession(
                        user.getUserId());

        Long patientId = patientProfileRepository
                .findByUserId(user.getUserId())
                .map(PatientProfile::getPatientId)
                .orElse(null);

        // Save successful login audit

        auditLogService.logSuccess(
                user.getUserId(),
                patientId,
                "AUTHENTICATION",
                user.getUserId(),
                "LOGIN",
                "Login successful",
                null,
                null);

        return new LoginResponse(
                user.getUserId(),
                user.getFullName(),
                user.getUsername(),
                roles,
                false,
                null,
                tokens);
    }

    // 3. Normalize email

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {

            throw new BadRequestException(
                    "Email is required");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    // 4. Validate password

    private void validatePassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 8) {

            throw new BadRequestException(
                    "Password must contain at least 8 characters");
        }

        if (password.getBytes(StandardCharsets.UTF_8)
                .length > 72) {

            throw new BadRequestException(
                    "Password must not exceed 72 UTF-8 bytes");
        }
    }
}