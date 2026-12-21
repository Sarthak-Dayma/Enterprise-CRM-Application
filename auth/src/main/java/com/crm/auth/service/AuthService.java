package com.crm.auth.service;

import org.springframework.security.access.AccessDeniedException;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.crm.auth.config.JwtTokenProvider;
import com.crm.auth.dto.AuthResponse;
import com.crm.auth.dto.LoginRequest;
import com.crm.auth.dto.RegisterRequest;
import com.crm.auth.entity.Role;
import com.crm.auth.entity.User;
import com.crm.auth.repository.RoleRepository;
import com.crm.auth.repository.UserRepository;

@Service
@Transactional
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    /**
     * Register a new user
     */
    public String register(RegisterRequest request) {
        // Public sign-up always creates a new company with its first admin.
        // Adding someone to an existing company requires that company's admin.
        if (request.getCompanyId() != null && !request.getCompanyId().isEmpty()) {
            requireAdminOf(request.getCompanyId());
        } else {
            request.setRole("ROLE_ADMIN");
        }
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setCompanyName(request.getCompanyName());

        // companyId: use provided one (for team members) or generate new UUID (for
        // admin signup)
        if (request.getCompanyId() != null && !request.getCompanyId().isEmpty()) {
            user.setCompanyId(request.getCompanyId());
        } else {
            user.setCompanyId(UUID.randomUUID().toString());
        }

        // Assign role – public signups default to ROLE_ADMIN
        String roleName = request.getRole() != null ? request.getRole() : "ROLE_ADMIN";
        Role role = roleRepository.findByName(Role.RoleName.valueOf(roleName))
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
        user.setRoles(Collections.singleton(role));

        userRepository.save(user);
        return "User registered successfully!";
    }

    /**
     * Authenticate user and return JWT token
     */
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        User user = userRepository.findUserWithRolesAndPermissions(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update last login time
        user.setLastLoginAt(java.time.LocalDateTime.now());
        userRepository.save(user);
        String jwt = tokenProvider.generateToken(authentication, user.getCompanyId(), user.getId());

        java.util.Set<String> permissions = new java.util.HashSet<>();
        if (user.getRoles() != null) {
            user.getRoles().forEach(role -> {
                if (role.getPermissions() != null) {
                    role.getPermissions().forEach(p -> permissions.add(p.getName()));
                }
            });
        }

        // Add direct user permissions
        if (user.getPermissions() != null) {
            user.getPermissions().forEach(p -> permissions.add(p.getName()));
        }

        return new AuthResponse(jwt, user.getId(), user.getUsername(), user.getEmail(),
                user.getFullName(), user.getCompanyName(), user.getCompanyId(), roles, permissions);
    }

    /** The signed-in user, or an access error. */
    public User caller() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Sign in required");
        }
        return userRepository.findByUsernameOrEmail(auth.getName(), auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Sign in required"));
    }

    private boolean isAdmin(User user) {
        return getRoles(user).contains("ROLE_ADMIN");
    }

    public void requireSameCompany(String companyId) {
        if (!companyId.equals(caller().getCompanyId())) {
            throw new AccessDeniedException("That company is not yours");
        }
    }

    private void requireAdminOf(String companyId) {
        User me = caller();
        if (!isAdmin(me) || !companyId.equals(me.getCompanyId())) {
            throw new AccessDeniedException("Only a company admin can do this");
        }
    }

    public void requireAdminOver(Long userId) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        requireAdminOf(target.getCompanyId());
    }

    public void requireSelfOrAdmin(Long userId) {
        if (!caller().getId().equals(userId)) {
            requireAdminOver(userId);
        }
    }

    public void changePassword(String currentPassword, String newPassword) {
        User me = caller();
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, me.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new RuntimeException("New password must be at least 8 characters");
        }
        me.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(me);
    }

    public List<String> getRoles(User user) {
        return user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());
    }

    private com.crm.auth.dto.UserDTO toUserDTO(User user) {
        java.util.Set<String> permissions = new java.util.HashSet<>();
        if (user.getRoles() != null) {
            user.getRoles().forEach(role -> {
                if (role.getPermissions() != null) {
                    role.getPermissions().forEach(p -> permissions.add(p.getName()));
                }
            });
        }
        if (user.getPermissions() != null) {
            user.getPermissions().forEach(p -> permissions.add(p.getName()));
        }

        return new com.crm.auth.dto.UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getCompanyName(),
                user.getCompanyId(),
                getRoles(user),
                user.isEnabled(),
                permissions);
    }

    /**
     * Get all users
     */
    public List<com.crm.auth.dto.UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get users filtered by companyId (UUID)
     */
    public List<com.crm.auth.dto.UserDTO> getUsersByCompanyId(String companyId) {
        return userRepository.findByCompanyId(companyId).stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update user role
     */
    public void updateUserRole(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Role role = roleRepository.findByName(Role.RoleName.valueOf(roleName))
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));

        user.setRoles(Collections.singleton(role));
        userRepository.save(user);
    }

    @Autowired
    private com.crm.auth.repository.PermissionRepository permissionRepository;

    public void grantPermission(Long userId, String permissionName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        com.crm.auth.entity.Permission permission = permissionRepository.findByName(permissionName)
                .orElseThrow(() -> new RuntimeException("Permission not found: " + permissionName));

        java.util.Set<com.crm.auth.entity.Permission> perms = new java.util.HashSet<>(user.getPermissions());
        perms.add(permission);
        user.setPermissions(perms);
        userRepository.save(user);
    }

    public void revokePermission(Long userId, String permissionName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        com.crm.auth.entity.Permission permission = permissionRepository.findByName(permissionName)
                .orElseThrow(() -> new RuntimeException("Permission not found: " + permissionName));

        java.util.Set<com.crm.auth.entity.Permission> perms = new java.util.HashSet<>(user.getPermissions());
        perms.remove(permission);
        user.setPermissions(perms);
        userRepository.save(user);
    }

    public void updateUserProfile(Long userId, com.crm.auth.dto.UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        userRepository.save(user);
    }

    public com.crm.auth.dto.UserDTO getCurrentUser(String username) {
        User user = userRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return toUserDTO(user);
    }
}
