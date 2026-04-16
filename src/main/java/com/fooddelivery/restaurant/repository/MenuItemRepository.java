package com.fooddelivery.restaurant.repository;

import com.fooddelivery.restaurant.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    // All items for a restaurant (including unavailable)
    List<MenuItem> findByRestaurantId(Long restaurantId);

    // Only available items — shown to customers
    List<MenuItem> findByRestaurantIdAndIsAvailable(Long restaurantId, boolean isAvailable);
}