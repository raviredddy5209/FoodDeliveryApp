package com.fooddelivery.admin.service;

import com.fooddelivery.common.enums.Role;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.user.dto.UserResponseDto;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired private UserRepository userRepository;
    @Autowired private RestaurantRepository restaurantRepository;
    @Autowired private OrderRepository orderRepository;

    // ───────────────── STATS ─────────────────
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userRepository.count());
        stats.put("totalRestaurants", restaurantRepository.count());
        stats.put("totalOrders", orderRepository.count());
        stats.put("totalRevenue", orderRepository.sumDeliveredRevenue());

        stats.put("customers",
                userRepository.findByRole(Role.ROLE_CUSTOMER).size());
        stats.put("restaurantOwners",
                userRepository.findByRole(Role.ROLE_RESTAURANT_OWNER).size());
        stats.put("deliveryPartners",
                userRepository.findByRole(Role.ROLE_DELIVERY_PARTNER).size());

        return stats;
    }

    // ───────────────── USERS ─────────────────
    public List<UserResponseDto> getAllUsers() {
        List<User> users = userRepository.findAll();

        return users.stream()
                .map(u -> new UserResponseDto(
                        u.getId(),
                        u.getName(),
                        u.getEmail(),
                        u.getPhone(),
                        u.getRole(),
                        u.isActive()))
                .collect(Collectors.toList());
    }

    // ───────────────── ORDERS ─────────────────
    /**
     * 
     * 					This method:

						public List<?> getAllOrders() {
  	 				return orderRepository.findAllByOrderByCreatedAtDesc();
										}

👉 				returns Order ENTITY directly

				And your entity has:

				@ManyToOne(fetch = FetchType.LAZY)
				private User customer;

				@ManyToOne(fetch = FetchType.LAZY)
					private Restaurant restaurant;
				❌ WHAT HAPPENS

				Spring tries to convert Order → JSON

				Then:

					order.getCustomer().getName()  ❌
					order.getRestaurant().getName() ❌

👉					 Session is closed
👉 					Lazy loading fails
👉				 💥 LazyInitializationException → 500 error
     * @return
     */
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAllOrdersDto();
    }

    // ───────────────── RESTAURANTS ─────────────────
    public List<RestaurantResponseDto> getAllRestaurants() {
        return restaurantRepository.findAllRestaurantsDto();//findall
    }

    // ───────────────── DEACTIVATE USER ─────────────────
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setActive(false);
        userRepository.save(user);
    }
}