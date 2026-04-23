package com.fooddelivery.common.enums;

// Tracks the payment lifecycle independently from order status
// INITIATED → payment window opened but not completed
// SUCCESS   → Razorpay confirmed payment
// FAILED    → payment failed or user closed window
// REFUNDED  → refund issued on order cancellation
public enum PaymentStatus {
    INITIATED,
    SUCCESS,
    FAILED,
    REFUNDED
}