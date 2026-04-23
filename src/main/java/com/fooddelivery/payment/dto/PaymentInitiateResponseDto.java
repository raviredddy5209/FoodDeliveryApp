package com.fooddelivery.payment.dto;

// Response DTO sent back to frontend after creating Razorpay order
// Frontend uses these fields to open the Razorpay payment modal
// razorpayOrderId is the key field — Razorpay modal needs this
public class PaymentInitiateResponseDto {

    private Long orderId;          // our internal order ID
    private String razorpayOrderId; // Razorpay's order ID (order_xxxx)
    private Long amountInPaise;    // amount in smallest unit (₹280 = 28000)
    private String currency;       // "INR"
    private String keyId;          // Razorpay public key (safe to send to frontend)

    public PaymentInitiateResponseDto() {}

    public PaymentInitiateResponseDto(Long orderId, String razorpayOrderId,
                                       Long amountInPaise, String currency,
                                       String keyId) {
        this.orderId = orderId;
        this.razorpayOrderId = razorpayOrderId;
        this.amountInPaise = amountInPaise;
        this.currency = currency;
        this.keyId = keyId;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public Long getAmountInPaise() { return amountInPaise; }
    public void setAmountInPaise(Long amountInPaise) { this.amountInPaise = amountInPaise; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getKeyId() { return keyId; }
    public void setKeyId(String keyId) { this.keyId = keyId; }
}