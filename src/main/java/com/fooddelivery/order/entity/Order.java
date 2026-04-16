package com.fooddelivery.order.entity;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

// Maps to 'orders' table
// Central entity — links customer, restaurant, and delivery
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── RELATIONSHIP: Many Orders → One Customer (User) ───────────────
    // One customer can place many orders
    // DB: orders table has customer_id (FK → users.id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    // ── RELATIONSHIP: Many Orders → One Restaurant ────────────────────
    // One restaurant can have many orders
    // DB: orders table has restaurant_id (FK → restaurants.id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    // ── RELATIONSHIP: One Order HAS MANY OrderItems ───────────────────
    // One order can have multiple items (Butter Chicken + Naan + Pepsi)
    // mappedBy = "order" means OrderItem.java has field 'order' that owns this
    // CascadeType.ALL = saving order also saves its items
    //                   deleting order also deletes its items
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderItem> orderItems;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    // Current state in the lifecycle
    // WebSocket pushes to customer every time this changes
    private OrderStatus status = OrderStatus.PLACED;

    @Column(nullable = false)
    // Sum of all order items (quantity × price)
    private Double totalAmount;

    @Column(nullable = false)
    private String deliveryAddress;

    @Column
    // Optional instructions like "no onions" or "ring the bell"
    private String notes;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column
    // Set when status becomes DELIVERED
    private LocalDateTime deliveredAt;

    // ── Constructors ──────────────────────────────────────────────────
    public Order() {}

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public void setRestaurant(Restaurant restaurant) { this.restaurant = restaurant; }
    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }
}