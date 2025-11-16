package com.manvastra.controller.admin;

import com.manvastra.dto.ApiResponse;
import com.manvastra.entity.AuditLog;
import com.manvastra.repository.ProductRepository;
import com.manvastra.repository.UserRepository;
import com.manvastra.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard") // Add /api prefix
@RequiredArgsConstructor
public class AdminDashboardController {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalProducts", productRepository.count());
            stats.put("totalUsers", userRepository.count());
            stats.put("activeProducts", productRepository.findByActiveTrue().size());

            List<AuditLog> recentLogs = auditLogService.getRecentLogs();
            stats.put("recentActivity", recentLogs);

            return ResponseEntity.ok(ApiResponse.success("Dashboard stats fetched", stats));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch stats", e.getMessage()));
        }
    }
}
