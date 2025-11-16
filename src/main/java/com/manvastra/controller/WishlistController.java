package com.manvastra.controller;

import com.manvastra.dto.ApiResponse;
import com.manvastra.entity.User;
import com.manvastra.entity.WishlistItem;
import com.manvastra.service.UserService;
import com.manvastra.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
@CrossOrigin(origins = { "http://localhost:3000", "http://localhost:5173" })
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserService userService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByEmail(authentication.getName());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WishlistItem>>> getWishlistItems() {
        try {
            User user = getCurrentUser();
            List<WishlistItem> wishlistItems = wishlistService.getWishlistItems(user);
            return ResponseEntity.ok(ApiResponse.success("Wishlist items fetched successfully", wishlistItems));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch wishlist items", e.getMessage()));
        }
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<WishlistItem>> addToWishlist(@PathVariable Long productId) {
        try {
            User user = getCurrentUser();
            WishlistItem wishlistItem = wishlistService.addToWishlist(user, productId);
            return ResponseEntity.ok(ApiResponse.success("Item added to wishlist", wishlistItem));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to add item to wishlist", e.getMessage()));
        }
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<String>> removeFromWishlist(@PathVariable Long productId) {
        try {
            User user = getCurrentUser();
            wishlistService.removeFromWishlist(user, productId);
            return ResponseEntity.ok(ApiResponse.success("Item removed from wishlist", "Removed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to remove item from wishlist", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> clearWishlist() {
        try {
            User user = getCurrentUser();
            wishlistService.clearWishlist(user);
            return ResponseEntity.ok(ApiResponse.success("Wishlist cleared successfully", "All items removed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to clear wishlist", e.getMessage()));
        }
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkWishlistStatus(@PathVariable Long productId) {
        try {
            User user = getCurrentUser();
            boolean isInWishlist = wishlistService.isInWishlist(user, productId);
            return ResponseEntity
                    .ok(ApiResponse.success("Wishlist status checked", Map.of("isInWishlist", isInWishlist)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to check wishlist status", e.getMessage()));
        }
    }

    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> getWishlistCount() {
        try {
            User user = getCurrentUser();
            int count = wishlistService.getWishlistItemCount(user);
            return ResponseEntity.ok(ApiResponse.success("Wishlist count retrieved", Map.of("count", count)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get wishlist count", e.getMessage()));
        }
    }
}