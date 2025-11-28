package tori_meri.courseservice.controller;

import tori_meri.courseservice.dto.UserCreateRequest;
import tori_meri.courseservice.dto.UserResponse;
import tori_meri.courseservice.service.KeyCloakService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Management", description = "APIs for user management (Admin only)")
public class UserController {

    private final KeyCloakService keyCloakService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create user", description = "Create a new user (Admin only)")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        String currentUsername = getCurrentUsername();
        log.info("Creating user by admin: {}", currentUsername);
        UserResponse response = keyCloakService.createUser(request, currentUsername);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users", description = "Get all users (Admin only)")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("Getting all users by admin: {}", getCurrentUsername());
        List<UserResponse> users = keyCloakService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.claims['sub']")
    @Operation(summary = "Get user by ID", description = "Get user details by ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String userId) {
        log.info("Getting user by ID: {} by user: {}", userId, getCurrentUsername());
        UserResponse user = keyCloakService.getUserById(userId);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.claims['sub']")
    @Operation(summary = "Update user", description = "Update user details")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UserCreateRequest request) {
        String currentUsername = getCurrentUsername();
        log.info("Updating user {} by: {}", userId, currentUsername);
        UserResponse response = keyCloakService.updateUser(userId, request, currentUsername);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{userId}/password")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.claims['sub']")
    @Operation(summary = "Update password", description = "Update user password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable String userId,
            @RequestBody Map<String, String> request) {
        String currentUsername = getCurrentUsername();
        String newPassword = request.get("newPassword");
        log.info("Updating password for user {} by: {}", userId, currentUsername);
        keyCloakService.updatePassword(userId, newPassword, currentUsername);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign roles", description = "Assign roles to user (Admin only)")
    public ResponseEntity<Void> assignRoles(
            @PathVariable String userId,
            @RequestBody Map<String, List<String>> request) {
        String currentUsername = getCurrentUsername();
        List<String> roles = request.get("roles");
        log.info("Assigning roles to user {} by: {}", userId, currentUsername);
        keyCloakService.assignRoles(userId, roles, currentUsername);
        return ResponseEntity.ok().build();
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}