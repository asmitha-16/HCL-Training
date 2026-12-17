package com.hcl.mock6.security.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Demonstrates public, authenticated, student-accessible, and admin-restricted endpoints.
 */
@RestController
@RequestMapping("/api")
public class DemoSecurityController {

    @GetMapping("/public/health")
    public Map<String, String> publicHealth() {
        return Map.of(
                "status", "UP",
                "access", "PUBLIC"
        );
    }

    @GetMapping("/profile")
    public Map<String, Object> authenticatedProfile(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return Map.of(
                "username", authentication.getName(),
                "roles", roles,
                "access", "AUTHENTICATED"
        );
    }

    @GetMapping("/student/dashboard")
    public Map<String, String> studentDashboard(Authentication authentication) {
        return Map.of(
                "message", "Welcome to the Student Dashboard, " + authentication.getName(),
                "requiredRole", "STUDENT or ADMIN"
        );
    }

    @GetMapping("/admin/audit")
    public Map<String, String> adminAudit(Authentication authentication) {
        return Map.of(
                "message", "Sensitive security audit log accessed by " + authentication.getName(),
                "requiredRole", "ADMIN"
        );
    }
}
