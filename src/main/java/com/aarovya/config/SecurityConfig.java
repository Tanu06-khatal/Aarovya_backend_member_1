package com.aarovya.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.aarovya.repository.AuthSessionRepository;

import com.aarovya.security.CustomUserDetailsService;
import com.aarovya.security.JwtService;
import com.aarovya.security.JwtAuthenticationFilter;
import com.aarovya.security.AuthenticationEntryPointImpl;
import com.aarovya.security.AccessDeniedHandlerImpl;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final AuthSessionRepository sessionRepository;

    private final AuthenticationEntryPointImpl authenticationEntryPoint;
    private final AccessDeniedHandlerImpl accessDeniedHandler;

    public SecurityConfig(
            CustomUserDetailsService userDetailsService,
            JwtService jwtService,
            AuthSessionRepository sessionRepository,
            AuthenticationEntryPointImpl authenticationEntryPoint,
            AccessDeniedHandlerImpl accessDeniedHandler) {

        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.sessionRepository = sessionRepository;
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    // 1. Password hashing

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }

    // 2. Authentication manager

    @Bean
    public AuthenticationManager authenticationManager(
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(
                        userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    // 3. Security configuration

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(
                        jwtService,
                        userDetailsService,
                        sessionRepository,
                        authenticationEntryPoint);

        http

            // Disable unused login mechanisms

            .csrf(AbstractHttpConfigurer::disable)

            .cors(Customizer.withDefaults())

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .logout(AbstractHttpConfigurer::disable)

            // Use JWT instead of HTTP sessions

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))

            // Handle security errors

            .exceptionHandling(exception ->
                exception
                    .authenticationEntryPoint(
                            authenticationEntryPoint)
                    .accessDeniedHandler(
                            accessDeniedHandler))

            // Configure API access

            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                        DispatcherType.ERROR)
                    .permitAll()

                // Public authentication APIs

                .requestMatchers(
                    HttpMethod.POST,

                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/api/v1/auth/refresh",
                    "/api/v1/auth/verify-email",
                    "/api/v1/auth/forgot-password",
                    "/api/v1/auth/reset-password"

                ).permitAll()

                // Admin APIs

                .requestMatchers("/api/v1/admin/**")
                    .hasRole("ADMIN")

                // All remaining APIs require authentication

                .anyRequest()
                    .authenticated()
            )

            // Add JWT filter

            .addFilterBefore(
                    jwtFilter,
                    UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}