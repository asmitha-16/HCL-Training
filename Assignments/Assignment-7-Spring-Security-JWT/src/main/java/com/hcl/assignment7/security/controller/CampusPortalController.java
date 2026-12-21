package com.hcl.assignment7.security.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exposes one public endpoint and multiple protected / role-restricted endpoints.
 */
@RestController
@RequestMapping("/api")
public class CampusPortalController {

    /**
     * Public endpoint — accessible without authentication.
     */
    @GetMapping("/public/health")
    public ResponseEntity<Map<String, Object>> publicHealth() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "assignment7-spring-security-jwt");
        body.put("access", "PUBLIC");
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(body);
    }

    /**
     * Protected endpoint — accessible to any authenticated user (STUDENT or ADMIN).
     */
    @GetMapping("/protected/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> profile(Authentication authentication) {
        List<String> roles = extractRoles(authentication);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", authentication.getName());
        body.put("roles", roles);
        body.put("access", "AUTHENTICATED");
        body.put("message", "Protected profile retrieved successfully");
        return ResponseEntity.ok(body);
    }

    /**
     * Protected role-based endpoint — accessible to STUDENT and ADMIN roles.
     */
    @GetMapping("/students/dashboard")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> studentDashboard(Authentication authentication) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("user", authentication.getName());
        body.put("roles", extractRoles(authentication));
        body.put("access", "ROLE_STUDENT or ROLE_ADMIN");
        body.put("enrolledCourses", List.of("Spring Security", "JWT & OAuth2", "REST API Design"));
        body.put("pendingAssignments", 1);
        return ResponseEntity.ok(body);
    }

    /**
     * Protected role-based endpoint — restricted strictly to ADMIN.
     */
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminUsers(Authentication authentication) {
        List<Map<String, Object>> users = List.of(
                Map.of("username", "student.test", "role", "ROLE_STUDENT", "credentialType", "TEST_ONLY"),
                Map.of("username", "admin.test", "role", "ROLE_ADMIN", "credentialType", "TEST_ONLY")
        );
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("requestedBy", authentication.getName());
        body.put("access", "ROLE_ADMIN only");
        body.put("totalUsers", users.size());
        body.put("users", users);
        return ResponseEntity.ok(body);
    }

    /**
     * Protected role-based endpoint — restricted strictly to ADMIN.
     */
    @GetMapping("/admin/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> adminOverview(Authentication authentication) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("requestedBy", authentication.getName());
        body.put("access", "ROLE_ADMIN only");
        body.put("activeMode", "STATELESS_JWT");
        body.put("passwordHashing", "BCrypt (strength 12)");
        body.put("csrfPolicy", "DISABLED (Bearer token only, no session cookies)");
        return ResponseEntity.ok(body);
    }

    private List<String> extractRoles(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }
}
