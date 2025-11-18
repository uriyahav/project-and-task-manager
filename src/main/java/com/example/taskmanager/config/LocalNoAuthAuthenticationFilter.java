package com.example.taskmanager.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Populates the SecurityContext with an ADMIN user when security is disabled,
 * allowing @PreAuthorize checks to keep passing without touching controllers.
 */
public class LocalNoAuthAuthenticationFilter extends OncePerRequestFilter {
    private static final List<GrantedAuthority> AUTHORITIES = List.of(
            new SimpleGrantedAuthority("ROLE_ADMIN"),
            new SimpleGrantedAuthority("ROLE_USER")
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current == null) {
            Jwt jwt = Jwt.withTokenValue("local-dev-token")
                    .header("alg", "none")
                    .claim("sub", "local-dev")
                    .claim("cognito:groups", List.of("admin", "user"))
                    .claim("roles", List.of("admin", "user"))
                    .build();
            JwtAuthenticationToken auth = new JwtAuthenticationToken(jwt, AUTHORITIES);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        filterChain.doFilter(request, response);
    }
}

