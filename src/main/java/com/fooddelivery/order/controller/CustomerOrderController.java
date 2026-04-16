package com.fooddelivery.order.controller;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.order.dto.OrderRequestDto;
import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.order.service.OrderService;
import com.fooddelivery.restaurant.dto.MenuItemResponseDto;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Customer APIs — browse restaurants, place orders, view history
// Protected: hasRole("CUSTOMER") in SecurityConfig
@RestController
@RequestMapping("/api/customer")
public class CustomerOrderController {

    @Autowired private OrderService orderService;
    @Autowired private RestaurantService restaurantService;

    // GET /api/customer/restaurants?city=Hyderabad
    // Browse open restaurants
    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantResponseDto>> getRestaurants(
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok(restaurantService.fetchRestaurants(city));
    }

    // GET /api/customer/restaurants/{id}/menu
    // View available menu items
    @GetMapping("/restaurants/{id}/menu")
    public ResponseEntity<List<MenuItemResponseDto>> getMenu(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getMenuItems(id, true));
        // true = only available items
    }

    // POST /api/customer/orders
    // Place a new order
    @PostMapping("/orders")
    public ResponseEntity<OrderResponseDto> placeOrder(
            @RequestBody OrderRequestDto dto,
            Authentication auth) {
        // auth.getName() = customer email from JWT (set by JwtRequestFilter)
        OrderResponseDto response = orderService.placeOrder(auth.getName(), dto);
        return ResponseEntity.ok(response);
    }

    // GET /api/customer/orders
    // View my order history
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponseDto>> myOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.getCustomerOrders(auth.getName()));
    }

    // PUT /api/customer/orders/{id}/cancel
    // Cancel order (only if PLACED or CONFIRMED)
    @PutMapping("/orders/{orderId}/cancel")
    public ResponseEntity<String> cancelOrder(
            @PathVariable Long orderId,
            Authentication auth) {
        orderService.cancelOrder(orderId, auth.getName());
        return ResponseEntity.ok("Order cancelled successfully");
    }
}