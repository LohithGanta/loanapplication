package com.example.demo.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserJwtAuthenticationFilterTest {

    private static final String SECRET = "test-user-jwt-secret-with-more-than-32-bytes";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatesBorrowerTokenForApplyRoute() throws Exception {
        UserJwtAuthenticationFilter filter = new UserJwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = requestWithToken(token("borrower@example.com", Map.of()));
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            continued.set(true);
            assertEquals("borrower@example.com",
                    SecurityContextHolder.getContext().getAuthentication().getName());
            assertTrue(SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_USER")));
        });

        assertTrue(continued.get());
    }

    @Test
    void authenticatesBorrowerTokenWithExplicitUserRole() throws Exception {
        UserJwtAuthenticationFilter filter = new UserJwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = requestWithToken(
                token("borrower@example.com", Map.of("roles", List.of("ROLE_USER"))));
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            continued.set(true);
            assertTrue(SecurityContextHolder.getContext().getAuthentication()
                    .getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_USER")));
        });

        assertTrue(continued.get());
    }

    @Test
    void rejectsAdminTokenForBorrowerRoute() throws Exception {
        UserJwtAuthenticationFilter filter = new UserJwtAuthenticationFilter(SECRET);
        MockHttpServletRequest request = requestWithToken(
                token("admin@example.com", Map.of("roles", List.of("ROLE_ADMIN"))));
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> continued.set(true));

        assertFalse(continued.get());
        assertEquals(403, response.getStatus());
    }

    private MockHttpServletRequest requestWithToken(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/loan/apply");
        request.setServletPath("/api/loan/apply");
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }

    private String token(String subject, Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();
    }
}
