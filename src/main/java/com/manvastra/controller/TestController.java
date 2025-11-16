package com.manvastra.controller;

import com.manvastra.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@CrossOrigin(origins = { "http://localhost:3000", "http://localhost:5173" })
public class TestController {

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Health check successful", "Backend is running successfully"));
    }

    @PostMapping("/echo")
    public ResponseEntity<ApiResponse<String>> echo(@RequestBody String message) {
        return ResponseEntity.ok(ApiResponse.success("Echo response", "Echo: " + message));
    }
}