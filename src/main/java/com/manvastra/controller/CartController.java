package com.manvastra.controller;

import com.manvastra.dto.ApiResponse;
import com.manvastra.dto.CartItemRequest;
import com.manvastra.entity.CartItem;
import com.manvastra.entity.User;
import com.manvastra.service.CartService;
import com.manvastra.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByEmail(authentication.getName());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CartItem>>> getCartItems() {
        try {
            User user = getCurrentUser();
            List<CartItem> cartItems = cartService.getCartItems(user);
            return ResponseEntity.ok(ApiResponse.success("Cart items fetched successfully", cartItems));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to fetch cart items", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CartItem>> addToCart(@RequestBody CartItemRequest request) {
        try {
            User user = getCurrentUser();
            CartItem cartItem = cartService.addToCart(
                    user,
                    request.getProductId(),
                    request.getQuantity(),
                    request.getSelectedSize(),
                    request.getSelectedColor(),
                    request.getSelectedFabric());
            return ResponseEntity.ok(ApiResponse.success("Item added to cart", cartItem));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to add item to cart", e.getMessage()));
        }
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<ApiResponse<Object>> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestBody Map<String, Integer> request) {
        try {
            User user = getCurrentUser();
            Integer quantity = request.get("quantity");
            CartItem cartItem = cartService.updateCartItem(user, cartItemId, quantity);

            if (cartItem == null) {
                return ResponseEntity.ok(ApiResponse.success("Item removed from cart", "Removed successfully"));
            }

            return ResponseEntity.ok(ApiResponse.success("Cart item updated", cartItem));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to update cart item", e.getMessage()));
        }
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<ApiResponse<String>> removeFromCart(@PathVariable Long cartItemId) {
        try {
            User user = getCurrentUser();
            cartService.removeFromCart(user, cartItemId);
            return ResponseEntity.ok(ApiResponse.success("Item removed from cart", "Removed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to remove item from cart", e.getMessage()));
        }
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> clearCart() {
        try {
            User user = getCurrentUser();
            cartService.clearCart(user);
            return ResponseEntity.ok(ApiResponse.success("Cart cleared successfully", "All items removed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to clear cart", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCartSummary() {
        try {
            User user = getCurrentUser();
            double total = cartService.getCartTotal(user);
            int itemCount = cartService.getCartItemCount(user);

            Map<String, Object> summary = Map.of(
                    "total", total,
                    "itemCount", itemCount);

            return ResponseEntity.ok(ApiResponse.success("Cart summary retrieved", summary));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get cart summary", e.getMessage()));
        }
    }
}