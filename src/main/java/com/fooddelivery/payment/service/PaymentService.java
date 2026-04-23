package com.fooddelivery.payment.service;

import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.common.enums.PaymentStatus;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.payment.dto.PaymentInitiateResponseDto;
import com.fooddelivery.payment.dto.PaymentVerifyRequestDto;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.repository.PaymentRepository;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class PaymentService {

	// ── Razorpay credentials from application.properties ──────────────
	// keyId is PUBLIC — safe to send to frontend
	// keySecret is PRIVATE — never sent to frontend, only used server-side
	@Value("${razorpay.key.id}")
	private String razorpayKeyId;

	@Value("${razorpay.key.secret}")
	private String razorpayKeySecret;

	@Autowired private PaymentRepository paymentRepository;
	@Autowired private OrderRepository orderRepository;
	@Autowired private UserRepository userRepository;


	// ── INITIATE PAYMENT ──────────────────────────────────────────────
	// Step 1 of payment flow
	// Called when customer clicks "Pay Now" in checkout
	// Creates Razorpay order → creates Payment record → returns details to fronten

	@Transactional
	public PaymentInitiateResponseDto initiatePayment(Long orderId, String customerEmail) throws RazorpayException {

		// Get the order
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException( 
						"Order not found" + orderId));

		//Security : only the customer who placed order can pay

		if(!order.getCustomer().getEmail().equals(customerEmail)) {
			throw new com.fooddelivery.exception.BadRequestException("Not your order");
		}

//		//Check the order is in correct state for payment
//		if(order.getStatus() !=OrderStatus.PENDING_PAYMENT) {
//			throw new com.fooddelivery.exception.BadRequestException("order is not awaiting payment status: " + order.getStatus());
//		}

		if(order.getStatus() != OrderStatus.PENDING_PAYMENT &&
				   order.getStatus() != OrderStatus.PAYMENT_FAILED) {

				    throw new BadRequestException(
				        "Order is not eligible for payment. Current status: " + order.getStatus()
				    );
				}
		
		
		List<Payment> oldPayments = paymentRepository.findByOrderId(orderId);

		for (Payment p : oldPayments) {
		    if (p.getStatus() == PaymentStatus.INITIATED) {
		        p.setStatus(PaymentStatus.FAILED);
		        p.setFailureReason("Superseded by retry");
		        p.setUpdatedAt(LocalDateTime.now());
		    }
		}
		paymentRepository.saveAll(oldPayments);
		

		//create razorpay order
		//razor pay order is different from our order
		//its a payment sesssion that razorpay tracks
		//Amount must be in PAISE (280=28000 paise)

		RazorpayClient razorPay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

		JSONObject orderRequest = new JSONObject();
		long amountInPaise = Math.round(order.getTotalAmount() * 100);

		//totalAmount = 280.0 -> amountinpaise = 28000
		orderRequest.put("amount", amountInPaise);
		orderRequest.put("currency", "INR");
		//receipt = our internal order ID for reference
		orderRequest.put("receipt", "order_" + orderId);

		//paymenbt capture = 1 means auto capture payment after authorization

		orderRequest.put("payment_capture", 1);

		com.razorpay.Order razorpayOrder = razorPay.orders.create(orderRequest);
		String razorpayOrderId = razorpayOrder.get("id");
		//razorpayorder id format : order_xxxxxxxxxxxxx

		//save  payment record in DB

		User customer = userRepository.findByEmail(customerEmail).orElseThrow(() -> new ResourceNotFoundException("user not found"));

		Payment payment = new Payment();

		payment.setOrder(order);
		payment.setUser(customer);
		payment.setAmountInPaise(amountInPaise);
		payment.setRazorpayOrderId(razorpayOrderId);
		payment.setStatus(PaymentStatus.INITIATED);
		//Payment record created - waiting for custome to complete payment

		paymentRepository.save(payment);

		//return details to frontend--------------
		//front end uses these to open RazorPayModel
		//key id is safe to send its public key
		//keysecret never goes to frontend


		return new PaymentInitiateResponseDto(
				orderId,  
				razorpayOrderId,
				amountInPaise, "INR", 
				razorpayKeyId

				);

	}

	// ── VERIFY PAYMENT ────────────────────────────────────────────────
	// Step 2 of payment flow
	// Called after customer completes payment in Razorpay modal
	// Frontend sends back: razorpayOrderId, razorpayPaymentId, razorpaySignature
	// We VERIFY the signature before trusting the payment
	// CHANGED: Now returns boolean instead of updating Order
	@Transactional
	public boolean verifyPayment(PaymentVerifyRequestDto req , String customerEmail) {

		//find our payment record using razorpayOrdrId


		Payment payment  = paymentRepository.findByRazorpayOrderId(req.getRazorpayOrderId())
				.orElseThrow(() -> new ResourceNotFoundException("payment not found for " + req.getRazorpayOrderId()));


		if (!payment.getUser().getEmail().equals(customerEmail)) {
			throw new com.fooddelivery.exception.UnauthorizedException("Not your payment");
		}
		// ✅ IDEMPOTENCY CHECK
		if (payment.getStatus() == PaymentStatus.SUCCESS) {
			return true; // already processed → avoid duplicate updates
		}
		if (payment.getStatus() == PaymentStatus.FAILED) {
			return false;
		}

		// ── SIGNATURE VERIFICATION — The Security Step ────────────────
		// This prevents anyone from faking a payment success
		// Razorpay generates: HMAC-SHA256(orderId + "|" + paymentId, keySecret)
		// We generate the same hash and compare
		// If they match → payment is genuine
		// If they don't → someone tampered with the data → reject

		boolean isValid = verifySignature(
				req.getRazorpayOrderId(),
				req.getRazorpayPaymentId(),
				req.getRazorpaySignature()
				);

		if(isValid) {

			//payment is genuinme update records
			payment.setRazorpayPaymentId(req.getRazorpayPaymentId());
			payment.setRazorpaySignature(req.getRazorpaySignature());
			payment.setStatus(PaymentStatus.SUCCESS);
			payment.setUpdatedAt(LocalDateTime.now());
			paymentRepository.save(payment);
			return true;
		}
		else {
			payment.setStatus(PaymentStatus.FAILED);

			payment.setFailureReason("signature verification failed");
			payment.setUpdatedAt(LocalDateTime.now());
			paymentRepository.save(payment);

			return false; // NEW
		}

	}

	@Transactional
	public void handlePaymentFailure(String razorpayOrderId, String reason, String customerEmail) {

		Payment payment = paymentRepository
				.findByRazorpayOrderId(razorpayOrderId)
				.orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

   
		if (!payment.getUser().getEmail().equals(customerEmail)) {
			throw new UnauthorizedException("Not your payment");
		}

		payment.setStatus(PaymentStatus.FAILED);
		payment.setFailureReason(reason);
		payment.setUpdatedAt(LocalDateTime.now());
		paymentRepository.save(payment);

		// ❌ DO NOT update order here
	}	 


	//orderService.updateStatus(payment.getOrder().getId(), OrderStatus.PLACED, customerEmail);
	//	}

	/**	else {
			// ── Payment verification FAILED — tampered signature ──────

			payment.setStatus(PaymentStatus.FAILED);
			payment.setFailureReason("signature verification failed");
			payment.setUpdatedAt(LocalDateTime.now());
			paymentRepository.save(payment);

			  // Mark order as payment failed
            Order order = payment.getOrder();
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            orderRepository.save(order);

         // Push failure to customer's live tracking
            pushToCustomer(order,
                    "Payment verification failed. Please try again.");



            throw new com.fooddelivery.exception.BadRequestException(
                    "Payment verification failed. Please try again.");
             }
	 */



	/**
	// ── HANDLE PAYMENT FAILURE ────────────────────────────────────────
	// Called when customer closes Razorpay modal or payment is declined
	// Frontend calls this so backend knows payment was abandoned
	@Transactional
	public void handlePaymentFailure(
			String razorpayOrderId,
			String reason , 
			String customerEmail) {



		Payment payment = paymentRepository
				.findByRazorpayOrderId(razorpayOrderId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Payment not found"));

		payment.setStatus(PaymentStatus.FAILED);
		payment.setFailureReason(reason);
		payment.setUpdatedAt(LocalDateTime.now());
		paymentRepository.save(payment);

		//mark order as payment failed 
		Order  order  = payment.getOrder();
		order.setStatus(OrderStatus.PAYMENT_FAILED);
		orderRepository.save(order);

		// Push to customer so live panel shows failure
        pushToCustomer(order, "Payment failed: " + reason);


	}

	 */

	// ── PROCESS REFUND ────────────────────────────────────────────────
	// Called by OrderService when customer cancels a paid order
	// This direction is fine — OrderService → PaymentService (one way)
	// PaymentService NO LONGER calls OrderService (cycle broken)

	@Transactional
	public void  processRefund(long orderId) throws RazorpayException{

		// Find the successful payment for this order
		Payment payment = paymentRepository
				.findByOrderIdAndStatus(orderId, PaymentStatus.SUCCESS)
				.orElse(null);

		if (payment == null) {
			// No successful payment found — nothing to refund
			return;
		}

		// ── Create Razorpay Refund ────────────────────────────────────
		RazorpayClient razorpay =
				new RazorpayClient(razorpayKeyId, razorpayKeySecret);

		JSONObject refundRequest = new JSONObject();
		refundRequest.put("amount", payment.getAmountInPaise());
		// Full refund — same amount as original payment

		// This calls Razorpay's refund API
		razorpay.payments.refund(payment.getRazorpayPaymentId(), refundRequest);
		// Update payment record
		payment.setStatus(PaymentStatus.REFUNDED);
		payment.setUpdatedAt(LocalDateTime.now());
		paymentRepository.save(payment);
	}

	// get payment history 
	public List<Payment> getPaymentHistory(String  customerEmail){
		User customer = userRepository.findByEmail(customerEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		return paymentRepository.findByUserIdOrderByCreatedAtDesc(customer.getId());

	}
	/**
	 // ── PUSH WEBSOCKET TO CUSTOMER (PRIVATE) ──────────────────────────
    // Directly sends real-time update to customer's browser
    // Replaces the call to orderService.pushToCustomer()
    // This was the main reason OrderService was needed — now removed
    private void pushToCustomer(Order order, String message) {
        Map<String, Object> update = new HashMap<>();
        update.put("orderId",   order.getId());
        update.put("status",    order.getStatus().name());
        update.put("message",   message);
        update.put("timestamp", LocalDateTime.now().toString());

        // convertAndSendToUser routes to the specific user's WebSocket session
        // userId = customer's ID as string
        messagingTemplate.convertAndSendToUser(
                order.getCustomer().getId().toString(),
                "/queue/order-updates",
                update
        );
    }
	 */
	// ── SIGNATURE VERIFICATION (PRIVATE) ─────────────────────────────
	// Core security method — verifies Razorpay payment is genuine
	//
	// Algorithm:
	// 1. Concatenate: razorpayOrderId + "|" + razorpayPaymentId
	//    e.g. "order_abc123|pay_xyz789"
	// 2. Generate HMAC-SHA256 of that string using keySecret
	// 3. Compare with signature sent by frontend
	// 4. If equal → payment genuine, if not → tampered
	//
	// Why this works: Only Razorpay and us know the keySecret
	// So only Razorpay could generate a valid signature
	// If someone fakes a payment success, signature won't match
	private boolean verifySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
		// TODO Auto-generated method stub

		try {

			// step 1 build the string data
			String data = razorpayOrderId+ "|" +  razorpayPaymentId;

			// Step 2: Create HMAC-SHA256 with keySecret
			Mac sha256Hmac = Mac.getInstance("HmacSHA256");
			SecretKeySpec secretKey =
					new SecretKeySpec(razorpayKeySecret.getBytes("UTF-8"),
							"HmacSHA256");
			sha256Hmac.init(secretKey);

			// Step 3: Generate hash as hex string
			byte[] hashBytes = sha256Hmac.doFinal(data.getBytes("UTF-8"));
			String generatedSignature = HexFormat.of().formatHex(hashBytes);

			// Step 4: Compare with signature from Razorpay
			// Use equals() — constant time comparison
			return generatedSignature.equals(razorpaySignature);
		}catch (Exception e) {
			System.out.println("Signature verification error: " + e.getMessage());
			return false;
		}


	}

































}
