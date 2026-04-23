package com.fooddelivery.payment.dto;

// Request DTO for initiating payment
// Frontend sends this when customer clicks "Pay Now"
// Backend uses this to create Razorpay order and Payment record
public class PaymentRequestDto {

    // Which order to pay for
    private Long orderId;

    public PaymentRequestDto() {}

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
}