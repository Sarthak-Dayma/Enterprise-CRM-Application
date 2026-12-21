package com.crm.auth.controller;

import java.util.Collections;
import java.util.Map;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crm.auth.dto.AuthResponse;
import com.crm.auth.dto.LoginRequest;
import com.crm.auth.dto.RegisterRequest;
import com.crm.auth.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/register
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        String message = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Collections.singletonMap("message", message));
    }

    /**
     * POST /api/auth/login
     * Authenticate user and return JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/auth/users
     * Get all users
     */
    @GetMapping("/users")
    public ResponseEntity<java.util.List<com.crm.auth.dto.UserDTO>> getAllUsers() {
        return ResponseEntity.ok(authService.getUsersByCompanyId(authService.caller().getCompanyId()));
    }

    /**
     * GET /api/auth/users/company/{companyId}
     * Get users filtered by companyId (UUID)
     */
    @GetMapping("/users/company/{companyId}")
    public ResponseEntity<java.util.List<com.crm.auth.dto.UserDTO>> getUsersByCompanyId(
            @PathVariable String companyId) {
        authService.requireSameCompany(companyId);
        return ResponseEntity.ok(authService.getUsersByCompanyId(companyId));
    }

    /**
     * PUT /api/auth/users/{id}
     * Update user profile
     */
    @org.springframework.web.bind.annotation.PutMapping("/users/{id}")
    public ResponseEntity<String> updateUserProfile(@PathVariable Long id,
            @Valid @RequestBody com.crm.auth.dto.UpdateProfileRequest request) {
        authService.requireSelfOrAdmin(id);
        authService.updateUserProfile(id, request);
        return ResponseEntity.ok("User profile updated successfully!");
    }

    /**
     * PUT /api/auth/users/{id}/role
     * Update user role
     */
    @org.springframework.web.bind.annotation.PutMapping("/users/{id}/role")
    public ResponseEntity<String> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String roleName = request.get("role");
        authService.requireAdminOver(id);
        authService.updateUserRole(id, roleName);
        return ResponseEntity.ok("User role updated successfully!");
    }

    /**
     * PUT /api/auth/users/{id}/permissions
     * Grant a specific permission to user
     */
    @org.springframework.web.bind.annotation.PutMapping("/users/{id}/permissions")
    public ResponseEntity<String> grantPermission(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String permissionName = request.get("permission");
        authService.requireAdminOver(id);
        authService.grantPermission(id, permissionName);
        return ResponseEntity.ok("Permission granted successfully!");
    }

    /**
     * DELETE /api/auth/users/{id}/permissions
     * Revoke a specific permission from user
     */
    @org.springframework.web.bind.annotation.DeleteMapping("/users/{id}/permissions")
    public ResponseEntity<String> revokePermission(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String permissionName = request.get("permission");
        authService.requireAdminOver(id);
        authService.revokePermission(id, permissionName);
        return ResponseEntity.ok("Permission revoked successfully!");
    }

    /**
     * GET /api/auth/me
     * Get current user profile
     */
    @GetMapping("/me")
    public ResponseEntity<com.crm.auth.dto.UserDTO> getCurrentUser(java.security.Principal principal) {
        return ResponseEntity.ok(authService.getCurrentUser(principal.getName()));
    }

    /**
     * PUT /api/auth/me/password
     * Change the signed-in user's password
     */
    @org.springframework.web.bind.annotation.PutMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody Map<String, String> request) {
        authService.changePassword(request.get("currentPassword"), request.get("newPassword"));
        return ResponseEntity.ok(Collections.singletonMap("message", "Password changed"));
    }
}
