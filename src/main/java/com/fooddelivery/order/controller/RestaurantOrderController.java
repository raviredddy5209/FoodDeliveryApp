package com.fooddelivery.order.controller;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Restaurant order management APIs
// Protected: hasRole("RESTAURANT_OWNER")
@RestController
@RequestMapping("/api/restaurant")
public class RestaurantOrderController {

    @Autowired
    private OrderService orderService;

    // GET /api/restaurant/{id}/orders?status=PLACED
    // View all orders (optionally filtered by status)
    @GetMapping("/{restaurantId}/orders")
    public ResponseEntity<List<OrderResponseDto>> getOrders(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) OrderStatus status) {
        return ResponseEntity.ok(
                orderService.getRestaurantOrders(restaurantId, status));
    }

    // PUT /api/restaurant/orders/{id}/status
    // Update order status: CONFIRMED, PREPARING, READY
    // Body: { "status": "CONFIRMED" }
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<OrderResponseDto> updateStatus(
            @PathVariable Long orderId,
            @RequestBody Map<String, String> body,
            Authentication auth) {

        OrderStatus newStatus = OrderStatus.valueOf(body.get("status"));
        // OrderStatus.valueOf("CONFIRMED") → OrderStatus.CONFIRMED
        // Throws IllegalArgumentException if invalid status string

        OrderResponseDto updated =
                orderService.updateStatus(orderId, newStatus, auth.getName());
        return ResponseEntity.ok(updated);
    }
}