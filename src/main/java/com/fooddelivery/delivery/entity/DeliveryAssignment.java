package com.fooddelivery.delivery.entity;

import com.fooddelivery.order.entity.Order;
import com.fooddelivery.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Maps to 'delivery_assignments' table
// Created when a delivery partner accepts an order
// One-to-one with Order (each order has ONE delivery assignment)
@Entity
@Table(name = "delivery_assignments")
public class DeliveryAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── RELATIONSHIP: One Assignment → One Order ──────────────────────
    // One order has exactly one delivery assignment
    // DB: delivery_assignments has order_id (FK → orders.id)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    // unique = true ensures no two assignments for same order
    private Order order;

    // ── RELATIONSHIP: Many Assignments → One Delivery Partner ─────────
    // One delivery partner can have many assignments (over time)
    // DB: delivery_assignments has partner_id (FK → users.id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private User deliveryPartner;

    @Column
    private LocalDateTime acceptedAt;
    // When partner clicked "Accept Delivery"

    @Column
    private LocalDateTime pickedUpAt;
    // When partner marked "Picked Up" at restaurant

    @Column
    private LocalDateTime deliveredAt;
    // When partner marked "Delivered" to customer

    // ── Constructors ──────────────────────────────────────────────────
    public DeliveryAssignment() {}

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public User getDeliveryPartner() { return deliveryPartner; }
    public void setDeliveryPartner(User deliveryPartner) { this.deliveryPartner = deliveryPartner; }
    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(LocalDateTime acceptedAt) { this.acceptedAt = acceptedAt; }
    public LocalDateTime getPickedUpAt() { return pickedUpAt; }
    public void setPickedUpAt(LocalDateTime pickedUpAt) { this.pickedUpAt = pickedUpAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
}