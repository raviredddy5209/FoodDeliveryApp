package com.fooddelivery.payment.controller;


import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fooddelivery.order.service.OrderService;
import com.fooddelivery.payment.dto.PaymentInitiateResponseDto;
import com.fooddelivery.payment.dto.PaymentRequestDto;
import com.fooddelivery.payment.dto.PaymentVerifyRequestDto;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.service.PaymentService;
import com.razorpay.RazorpayException;

//Payment APIs — all protected by JWT
//Customer must be logged in to initiate or verify payment
@RestController 
@RequestMapping("/api/payment")
public class PaymentController {


	@Autowired
	private PaymentService paymentService;
	@Autowired
	private OrderService orderService;
	// ── INITIATE PAYMENT ──────────────────────────────────────────────
	// POST /api/payment/initiate
	// Body: { "orderId": 5 }
	// Called when customer clicks "Pay Now"
	// Returns Razorpay order details needed to open payment modal
	@PostMapping("/initiate")
	public  ResponseEntity<?> initiatePayment(
			@RequestBody PaymentRequestDto req,
			Authentication auth) {
		try {
			PaymentInitiateResponseDto response = 
					paymentService.initiatePayment(req.getOrderId(), auth.getName());

			return ResponseEntity.ok(response);
		}catch (RazorpayException e) {
			// Razorpay API call failed — network issue or invalid keys
			return ResponseEntity.internalServerError()
					.body(Map.of("Error", "payment initiation failed" + e.getMessage()));
		}catch(RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}

	// ── VERIFY PAYMENT ────────────────────────────────────────────────
	// POST /api/payment/verify
	// Body: { razorpayOrderId, razorpayPaymentId, razorpaySignature }
	// Called by frontend after Razorpay onSuccess callback
	// Backend verifies signature and confirms order
	@PostMapping("/verify")
	public ResponseEntity<?> verifyPayment(
			@RequestBody PaymentVerifyRequestDto req,
			Authentication auth) {

		boolean isValid =     paymentService.verifyPayment(req, auth.getName());

		if(isValid) {

		Long orderId = 	orderService.confirmOrderAfterPayment(req.getRazorpayOrderId(), auth.getName());
			return ResponseEntity.ok(Map.of(
				    "success", true,
				    "message", "Payment verified, order placed",
				    "orderId", orderId
				));
			//return ResponseEntity.ok(Map.of("success", true));
		}
		return ResponseEntity.badRequest().body(Map.of("success", false));

	}

	// ── HANDLE PAYMENT FAILURE ────────────────────────────────────────
	// POST /api/payment/failure
	// Body: { razorpayOrderId, reason }
	// Called when customer closes modal or payment is declined
	@PostMapping("/failure")
	public ResponseEntity<?> handleFailure(
			@RequestBody Map<String, String> body,
			Authentication auth) {
		try {
			//update payment
			paymentService.handlePaymentFailure(
					body.get("razorpayOrderId"),
					body.getOrDefault("reason", "Payment cancelled"),
					auth.getName()
					);
			
			// Step 2: update order (via order service)
			orderService.handlePaymentFailure(body.get("razorpayOrderId"));

			return ResponseEntity.ok(Map.of("message", "Payment failure recorded"));
			
		} catch (RuntimeException e) {
			
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}

	// ── PAYMENT HISTORY ───────────────────────────────────────────────
	// GET /api/payment/history
	// Returns all payment records for logged-in customer
	@GetMapping("/history")
	public ResponseEntity<List<Payment>> getPaymentHistory(Authentication auth) {
		
		return ResponseEntity.ok(
				paymentService.getPaymentHistory(auth.getName()));
	}
}


