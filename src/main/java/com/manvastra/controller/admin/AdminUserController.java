package com.manvastra.controller.admin;

import com.manvastra.dto.ApiResponse;
import com.manvastra.entity.User;
import com.manvastra.service.AuditLogService;
import com.manvastra.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users") // Add /api prefix
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<User>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        try {
            Page<User> users = userService.getAllUsers(PageRequest.of(page, size));
            return ResponseEntity.ok(ApiResponse.success("Users fetched", users));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch users", e.getMessage()));
        }
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<User>> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request,
            HttpServletRequest httpRequest) {
        try {
            User admin = getCurrentAdmin();
            User user = userService.getUserById(id);

            User.Role newRole = User.Role.valueOf(request.get("role"));
            user.setRole(newRole);
            User updated = userService.save(user);

            auditLogService.log(admin, "UPDATE_USER_ROLE", "USER", id,
                    "Changed role to: " + newRole, httpRequest);

            return ResponseEntity.ok(ApiResponse.success("Role updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update role", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<User>> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request,
            HttpServletRequest httpRequest) {
        try {
            User admin = getCurrentAdmin();
            User user = userService.getUserById(id);

            boolean enabled = request.get("enabled");
            user.setEnabled(enabled);
            User updated = userService.save(user);

            auditLogService.log(admin, "UPDATE_USER_STATUS", "USER", id,
                    "Set enabled to: " + enabled, httpRequest);

            return ResponseEntity.ok(ApiResponse.success("Status updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update status", e.getMessage()));
        }
    }

    private User getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByEmail(authentication.getName());
    }
}