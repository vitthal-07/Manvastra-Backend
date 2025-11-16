package com.manvastra.repository;

import com.manvastra.entity.WishlistItem;
import com.manvastra.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findByUser(User user);

    Optional<WishlistItem> findByUserAndProductId(User user, Long productId);

    void deleteByUser(User user);
}