
package com.aarovya.security;

import java.io.IOException;
import java.time.Instant;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.aarovya.repository.AuthSessionRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final CustomUserDetailsService userDetailsService;

    private final AuthSessionRepository sessionRepository;

    private final AuthenticationEntryPointImpl entryPoint;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService,
            AuthSessionRepository sessionRepository,
            AuthenticationEntryPointImpl entryPoint) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.sessionRepository = sessionRepository;
        this.entryPoint = entryPoint;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null
                || !header.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            String token = header.substring(7);

            Claims claims =
                    jwtService.parseAccessToken(token);

            Long userId =
                    jwtService.extractUserId(claims);

            Long sessionId =
                    jwtService.extractSessionId(claims);

            boolean validSession = sessionRepository
                .existsBySessionIdAndUserIdAndRevokedAtIsNullAndExpiresAtAfter(
                        sessionId,
                        userId,
                        Instant.now());

            if (!validSession) {
                throw new BadCredentialsException(
                        "Session is invalid");
            }

            CustomUserDetails userDetails =
                    userDetailsService.loadUserById(userId);

            if (!userDetails.isEnabled()
                    || !userDetails.isAccountNonLocked()) {

                throw new BadCredentialsException(
                        "Account is unavailable");
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request));

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException
                | IllegalArgumentException
                | UsernameNotFoundException
                | BadCredentialsException e) {

            SecurityContextHolder.clearContext();

            entryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException(
                            "Invalid authentication"));

            return;
        }

        filterChain.doFilter(request, response);
    }
}
