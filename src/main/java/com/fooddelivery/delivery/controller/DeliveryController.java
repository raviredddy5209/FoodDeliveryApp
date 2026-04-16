package com.fooddelivery.delivery.controller;

import com.fooddelivery.delivery.dto.DeliveryAssignmentDto;
import com.fooddelivery.delivery.entity.DeliveryAssignment;
import com.fooddelivery.delivery.service.DeliveryService;
import com.fooddelivery.order.dto.OrderResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Delivery partner APIs
// Protected: hasRole("DELIVERY_PARTNER") in SecurityConfig
@RestController
@RequestMapping("/api/delivery")
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    // GET /api/delivery/available
    // See all READY orders available for pickup
    @GetMapping("/available")
    public ResponseEntity<List<OrderResponseDto>> availableOrders() {
     //   return ResponseEntity.ok(deliveryService.getAvailableOrders());
        return ResponseEntity.ok(deliveryService.getReadyorders());
    }

    // POST /api/delivery/orders/{id}/accept
    // Accept a delivery
    @PostMapping("/orders/{orderId}/accept")
    public ResponseEntity<Map<String, Object>> acceptDelivery(
            @PathVariable Long orderId,
            Authentication auth) {

        DeliveryAssignment assignment =
                deliveryService.acceptDelivery(orderId, auth.getName());

        return ResponseEntity.ok(Map.of(
                "message",      "Delivery accepted!",
                "assignmentId", assignment.getId(),
                "acceptedAt",   assignment.getAcceptedAt().toString()
        ));
    }

    // PUT /api/delivery/orders/{id}/deliver
    // Mark as delivered to customer
    @PutMapping("/orders/{orderId}/deliver")
    public ResponseEntity<String> markDelivered(
            @PathVariable Long orderId,
            Authentication auth) {

        deliveryService.markDelivered(orderId, auth.getName());
        return ResponseEntity.ok("Order marked as delivered!");
    }

    // GET /api/delivery/my-assignments
    // View all my delivery history
    @GetMapping("/my-assignments")
    public ResponseEntity<List<DeliveryAssignmentDto>> myAssignments(
            Authentication auth) {
        return ResponseEntity.ok(deliveryService.getMyAssignments(auth.getName()));
    }
}