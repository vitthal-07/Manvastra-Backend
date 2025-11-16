package com.manvastra.service;

import com.manvastra.entity.Product;
import com.manvastra.entity.User;
import com.manvastra.entity.WishlistItem;
import com.manvastra.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistService {

    private final WishlistItemRepository wishlistItemRepository;
    private final ProductService productService;

    public List<WishlistItem> getWishlistItems(User user) {
        return wishlistItemRepository.findByUser(user);
    }

    public WishlistItem addToWishlist(User user, Long productId) {
        Product product = productService.getProductById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if item already exists in wishlist
        Optional<WishlistItem> existingItem = wishlistItemRepository
                .findByUserAndProductId(user, productId);

        if (existingItem.isPresent()) {
            throw new RuntimeException("Product already in wishlist");
        }

        WishlistItem wishlistItem = new WishlistItem();
        wishlistItem.setUser(user);
        wishlistItem.setProduct(product);
        return wishlistItemRepository.save(wishlistItem);
    }

    public void removeFromWishlist(User user, Long productId) {
        WishlistItem wishlistItem = wishlistItemRepository
                .findByUserAndProductId(user, productId)
                .orElseThrow(() -> new RuntimeException("Product not found in wishlist"));

        wishlistItemRepository.delete(wishlistItem);
    }

    public void clearWishlist(User user) {
        wishlistItemRepository.deleteByUser(user);
    }

    public boolean isInWishlist(User user, Long productId) {
        return wishlistItemRepository.findByUserAndProductId(user, productId).isPresent();
    }

    public int getWishlistItemCount(User user) {
        return getWishlistItems(user).size();
    }
}