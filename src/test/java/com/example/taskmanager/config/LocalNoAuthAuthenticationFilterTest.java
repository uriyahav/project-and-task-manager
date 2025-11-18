package com.example.taskmanager.config;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class LocalNoAuthAuthenticationFilterTest {
    private final LocalNoAuthAuthenticationFilter filter = new LocalNoAuthAuthenticationFilter();

    @AfterEach
    void cleanup(){
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_shouldPopulateSecurityContext() throws ServletException, IOException {
        filter.doFilterInternal(new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isInstanceOf(JwtAuthenticationToken.class);
        assertThat(authentication.getAuthorities()).extracting("authority")
                .containsExactlyInAnyOrder("ROLE_ADMIN","ROLE_USER");
    }
}

