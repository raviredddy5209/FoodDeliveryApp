package com.fooddelivery.admin.controller;

import com.fooddelivery.admin.service.AdminService;import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.restaurant.dto.RestaurantResponseDto;
import com.fooddelivery.user.dto.UserResponseDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Admin sees everything
// Protected via SecurityConfig
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ───────────────── STATS ─────────────────
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    // ───────────────── USERS ─────────────────
    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // ───────────────── ORDERS ─────────────────
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    // ───────────────── RESTAURANTS ─────────────────
    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantResponseDto>> getAllRestaurants() {
        return ResponseEntity.ok(adminService.getAllRestaurants());
    }

    // ───────────────── DEACTIVATE USER ─────────────────
    @PutMapping("/users/{userId}/deactivate")
    public ResponseEntity<String> deactivateUser(@PathVariable Long userId) {
        adminService.deactivateUser(userId);
        return ResponseEntity.ok("User deactivated");
    }
}