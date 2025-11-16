package com.manvastra.controller.admin;

import com.manvastra.dto.ApiResponse;
import com.manvastra.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/images")
@RequiredArgsConstructor
public class AdminImageController {

    private final CloudinaryService cloudinaryService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadImage(
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = cloudinaryService.uploadImage(file);
            Map<String, String> response = new HashMap<>();
            response.put("url", imageUrl);
            return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to upload image", e.getMessage()));
        }
    }

    @PostMapping("/upload-multiple")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> uploadMultipleImages(
            @RequestParam("files") List<MultipartFile> files) {
        try {
            List<String> imageUrls = cloudinaryService.uploadMultipleImages(files);
            Map<String, List<String>> response = new HashMap<>();
            response.put("urls", imageUrls);
            return ResponseEntity.ok(ApiResponse.success("Images uploaded successfully", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to upload images", e.getMessage()));
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<String>> deleteImage(@RequestParam("url") String imageUrl) {
        try {
            String publicId = cloudinaryService.getPublicIdFromUrl(imageUrl);
            if (publicId != null) {
                cloudinaryService.deleteImage(publicId);
                return ResponseEntity.ok(ApiResponse.success("Image deleted successfully", "Deleted"));
            }
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid image URL"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to delete image", e.getMessage()));
        }
    }
}
