package com.fooddelivery.payment.entity;

import com.fooddelivery.common.enums.PaymentStatus;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.user.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

// Maps to 'payments' table
// One payment record per order attempt
// If payment fails and customer retries, a new payment record is created
// Order has ONE successful payment linked to it
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Relationship: Payment BELONGS TO one Order ────────────────────
    // One order can have multiple payment attempts (retry after failure)
    // But only ONE will have status = SUCCESS
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // ── Relationship: Payment MADE BY one Customer ────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    // Amount in paise (Razorpay uses smallest currency unit)
    // ₹280 → stored as 28000
    private Long amountInPaise;

    @Column(nullable = false)
    private String currency = "INR";

    // ── Razorpay IDs ──────────────────────────────────────────────────
    // razorpayOrderId  → created by backend when initiating payment
    //                    format: order_xxxxxxxxxxxxxxxxxx
    // razorpayPaymentId → received from Razorpay after customer pays
    //                    format: pay_xxxxxxxxxxxxxxxxxx
    // razorpaySignature → HMAC-SHA256 hash for tamper verification
    @Column
    private String razorpayOrderId;

    @Column
    private String razorpayPaymentId;

    @Column
    private String razorpaySignature;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    // Current payment status
    private PaymentStatus status = PaymentStatus.INITIATED;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column
    // Set when payment is confirmed or fails
    private LocalDateTime updatedAt;

    @Column
    // Stores failure reason if payment fails
    // e.g. "Payment declined by bank"
    private String failureReason;

    // ── Constructors ──────────────────────────────────────────────────
    public Payment() {}

    // ── Getters and Setters ───────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Long getAmountInPaise() { return amountInPaise; }
    public void setAmountInPaise(Long amountInPaise) { this.amountInPaise = amountInPaise; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }
    public String getRazorpaySignature() { return razorpaySignature; }
    public void setRazorpaySignature(String razorpaySignature) { this.razorpaySignature = razorpaySignature; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
}