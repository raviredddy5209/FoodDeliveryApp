package com.fooddelivery.payment.repository;

import com.fooddelivery.common.enums.PaymentStatus;
import com.fooddelivery.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find payment by Razorpay order ID
    // Used when verifying payment after Razorpay callback
    // razorpayOrderId links backend payment record to Razorpay's record
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    // All payments for a specific order
    // An order can have multiple payment attempts (failed then retry)
    List<Payment> findByOrderId(Long orderId);

    // ✅ ADD THIS (for retry cleanup)
    List<Payment> findAllByOrderIdAndStatus(Long orderId, PaymentStatus status);
    // Find the successful payment for an order
    // Used when processing refunds on cancellation
    Optional<Payment> findByOrderIdAndStatus(Long orderId, PaymentStatus status);

    // Customer's payment history
    List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId);
}