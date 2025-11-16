package com.manvastra.controller.admin;

import com.manvastra.dto.ApiResponse;
import com.manvastra.dto.auth.AuthResponse;
import com.manvastra.dto.auth.LoginRequest;
import com.manvastra.entity.User;
import com.manvastra.security.JwtTokenProvider;
import com.manvastra.service.AuditLogService;
import com.manvastra.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/auth") // Add /api prefix
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditLogService auditLogService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> adminLogin(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            User user = userService.findByEmail(request.getEmail());

            // Verify admin role
            if (user.getRole() != User.Role.ADMIN) {
                auditLogService.log(user, "ADMIN_LOGIN_FAILED", "AUTH", null,
                        "Non-admin attempted admin login", httpRequest);
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Admin access required"));
            }

            String token = jwtTokenProvider.generateToken(user);

            auditLogService.log(user, "ADMIN_LOGIN", "AUTH", user.getId(),
                    "Admin logged in successfully", httpRequest);

            AuthResponse response = new AuthResponse(
                    userService.convertToDto(user), token, null);

            return ResponseEntity.ok(ApiResponse.success("Admin login successful", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid credentials"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> adminLogout(
            HttpServletRequest httpRequest) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User admin = userService.findByEmail(authentication.getName());

            auditLogService.log(admin, "ADMIN_LOGOUT", "AUTH", admin.getId(),
                    "Admin logged out", httpRequest);

            return ResponseEntity.ok(ApiResponse.success("Logout successful", "Logged out"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.success("Logout successful", "Logged out"));
        }
    }
}