package com.fooddelivery.order.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fooddelivery.common.enums.OrderStatus;
import com.fooddelivery.exception.BadRequestException;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.exception.UnauthorizedException;
import com.fooddelivery.order.dto.OrderRequestDto;
import com.fooddelivery.order.dto.OrderResponseDto;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderItem;
import com.fooddelivery.order.repository.OrderItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.repository.PaymentRepository;
import com.fooddelivery.payment.service.PaymentService;
import com.fooddelivery.restaurant.entity.MenuItem;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.restaurant.repository.MenuItemRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
import com.razorpay.RazorpayException;
//Core business logic for orders
//Every status change → SimpMessagingTemplate pushes to customer's browser
@Service
public class OrderService {
	
	  @Autowired private UserRepository userRepository;
	@Autowired private RestaurantRepository restaurantRepository;
	@Autowired private OrderRepository orderRepository;
	@Autowired private MenuItemRepository menuItemRepository;
	@Autowired private OrderItemRepository orderItemRepository;
	@Autowired private PaymentService paymentService;
	@Autowired private PaymentRepository paymentRepository;
//	@Autowired private com.fooddelivery.payment.repository.PaymentRepository paymentRepository;
	// ── THE WEBSOCKET SENDER ──────────────────────────────────────────
    // SimpMessagingTemplate = Spring's WebSocket message sender
    // Injected automatically because WebSocketConfig sets up the broker
    // Used to PUSH real-time updates to connected browser sessions
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
	
  
	//PLACE ORDER
	//@TRANSACTIONAL = ALLL DB OPERATIONS SUCEED OR ALL FAIL TOGETHER
	//IF SAVING ORDERITEM FAILS , THE ORDER ITSELF IS ALSO ROLLED BACK
	
	@Transactional
	public OrderResponseDto placeOrder(String customerEmail, OrderRequestDto dto) {
		
		//1.GET CUSTOMER FROM DB
		
		User customer = userRepository.findByEmail(customerEmail)
				.orElseThrow(() -> new ResourceNotFoundException("customer not found" + customerEmail));
		
		//2. GET RESTAURANT AND CHECK IF OPEN 
		
		Restaurant restaurant  = restaurantRepository.findById(dto.getRestaurantId())
				.orElseThrow(() -> new ResourceNotFoundException("Restaurant not found" + dto.getRestaurantId()));
		
		
		if(!restaurant.isOpen()) {
			throw new BadRequestException("Restaurant is currently closed");
		}
		if(dto.getItems() == null || dto.getItems().isEmpty()) {
			throw new BadRequestException("Order must have atleast one item");
		}
		
		//3.Create and save order
		Order order = new Order();
		order.setCustomer(customer);
		order.setRestaurant(restaurant);
		order.setDeliveryAddress(dto.getDeliveryAddress());
		order.setNotes(dto.getNotes());
		order.setStatus(OrderStatus.PENDING_PAYMENT);//changed from placed
		order.setTotalAmount(0.0);// placeholder - updated after items
		
		//save order first to get the id(needed for order items)
		Order savedOrder = orderRepository.save(order);
		
		//4. process each item and calculate total
		
		List<OrderItem> orderItems = new ArrayList<>();
		double total=0;
		
		for (OrderRequestDto.OrderItemRequestDto itemReq : dto.getItems()) {
			
			MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
					.orElseThrow(() -> new ResourceNotFoundException("Menu item not found" +  itemReq.getMenuItemId()));
			
			if(!menuItem.isAvailable()) {
				throw new BadRequestException(menuItem.getName() + "is currently not available");
			}
			
			if(itemReq.getQuantity() == null || itemReq.getQuantity() <= 0) {
			throw new BadRequestException("Quantity must be atleast 1");
			}
			
			//store price at time of order
			OrderItem oi = new OrderItem(
					savedOrder,
					menuItem,
					itemReq.getQuantity(),
					menuItem.getPrice() //current price  - saved to order irem 
					);
			
			orderItems.add(oi);
			total+=menuItem.getPrice() * itemReq.getQuantity();
		}
		
		// save all order items
		orderItemRepository.saveAll(orderItems);
	     // SQL: INSERT INTO order_items for each item
		
		//update total on the order
		savedOrder.setTotalAmount(total);
		orderRepository.save(savedOrder);
		
		
		//5. push real time update to customer
		//customer browser receives this instantly via websocket
		pushToCustomer(savedOrder,"order placed! waiting for restaurant confirmation");
		
 
		return toDto(savedOrder,orderItems);
	 
	 
	}
	//---------------------------UPDATE ORDER STATUS--------------------------
	//CALLED BY :
	//RESTAURANT : CONFIRMED,PREPARING,READY
	//DELIVERY PARTNER :PICKED_UP,DELIVERED
	@Transactional
	public OrderResponseDto updateStatus(Long orderId,
									OrderStatus newStatus,
									String userEmail) {
		
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Order not found :" + orderId));
		
		//Validate the transition is allowed
		validateStatusTransition(order.getStatus(),newStatus);
		
		order.setStatus(newStatus);
		
		if(newStatus == OrderStatus.DELIVERED) {
			order.setDeliveredAt(LocalDateTime.now());
		}
		
		orderRepository.save(order);
		
		//push real time update to customer every time status changes
		pushToCustomer(order, getStatusMessage(newStatus));
		
		return toDto(order , orderItemRepository.findByOrderId(orderId));
		
		
	}
	
	
	// NEW: Called AFTER payment success
    @Transactional
    public void handlePaymentSuccess(Long orderId, String email) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setStatus(OrderStatus.PLACED);
        orderRepository.save(order);

        pushToCustomer(order, "Payment successful! Order placed.");

        // Notify restaurant AFTER payment success
        Map<String, Object> restaurantNotif = new HashMap<>();
        restaurantNotif.put("orderId", order.getId());
        restaurantNotif.put("customerName", order.getCustomer().getName());
        restaurantNotif.put("totalAmount", order.getTotalAmount());

        messagingTemplate.convertAndSend(
                "/topic/restaurant/" + order.getRestaurant().getId() + "/new-order",
             (Object)   restaurantNotif
        );
    }
	
    @Transactional
    public void handlePaymentFailure(String razorpayOrderId) {

        Payment payment = paymentRepository
                .findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        Order order = payment.getOrder();

        order.setStatus(OrderStatus.PAYMENT_FAILED);
        orderRepository.save(order);

        pushToCustomer(order, "Payment failed. Please try again.");
    }
	
	//CANCEL ORDER
	@Transactional
	public void cancelOrder(Long orderId, String customerEmail) {
		Order order= orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found" + orderId));
		
		
		// only the customer who placed order can cancel
		if(!order.getCustomer().getEmail().equals(customerEmail)) {
			throw new UnauthorizedException("You can cancel yoyur order");
		}
		
		//Business rule :Only can cancel PLACED OR CONFIRMED
		
		if(order.getStatus() != OrderStatus.PLACED && 
				order.getStatus() !=OrderStatus.CONFIRMED &&
				order.getStatus() !=OrderStatus.PENDING_PAYMENT) {
			
			throw new com.fooddelivery.exception.BadRequestException(
					"cannot cancel order in status" +order.getStatus() 
			+ "only PLACED OR CONFIRMED orders can be cancelled");
		}
		
		order.setStatus(OrderStatus.CANCELLED);
		orderRepository.save(order);
	    pushToCustomer(order, "Your order has been cancelled.");
	    
	    // NEW: Call PaymentService for refund (correct separation)
        try {
			paymentService.processRefund(orderId);
		} catch (RazorpayException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		 
	}
		  
	@Transactional
	//Get customer Orders
	 public List<OrderResponseDto> getCustomerOrders(String email) {
	        User customer = userRepository.findByEmail(email)
	                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
	       
	     //   Fetch all orders of a customer → convert each order into OrderResponseDto → return as list
	                return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
	                		.stream()
	                		.map(o -> toDto(o,orderItemRepository.findByOrderId(o.getId())))
	                		.collect(Collectors.toList());
	                
	                
	          /*SELECT * FROM orders 
	                WHERE customer_id = ?
	                		ORDER BY created_at DESC; Convert to DTO
									toDto(o, items)

									Your custom method:

									takes Order
									takes its OrderItems
									builds OrderResponseDto      		
											List<OrderResponseDto> result = new ArrayList<>();

												List<Order> orders = orderRepository
        								.findByCustomerIdOrderByCreatedAtDesc(customer.getId());

											for (Order o : orders) {
    												List<OrderItem> items = orderItemRepository.findByOrderId(o.getId());
    							OrderResponseDto dto = toDto(o, items);
    													result.add(dto);
}

													return result;  
													
		@Query("SELECT o FROM Order o JOIN FETCH o.orderItems WHERE o.customer.id = :customerId ORDER BY o.createdAt DESC")
List<Order> findOrdersWithItems(Long customerId);											
			List<OrderItem> allItems = orderItemRepository.findByOrderCustomerId(customer.getId());
										return orderRepository.findOrdersWithItems(customer.getId())
        												.stream()
        										.map(o -> toDto(o, o.getOrderItems()))
        										.collect(Collectors.toList());
        										Orders + Items in ONE query
                                               No extra calls
	                		*/   		
	                
	
	 }
	 /* // GET RESTAURANT ORDERS
	  * alternate way to do with query
	 public List<OrderResponseDto> getRestaurantOrders(Long restaurantId, OrderStatus status){
		
		 List<Order> orders;
		 if(status !=null) {
			 orders = orderRepository.findOrdersWithRelations(restaurantId, status);
			 
		 }else {
			 orders = orderRepository.findOrdersWithRelations(restaurantId);
		 }
		//return orders.stream()
				// .map(o -> toDto(o,orderItemRepository.findByOrderId(o.getId())))
				// .collect(Collectors.toList()); 
		   return orders.stream()
		            .map(o -> {

		                // SAFELY fetch items (still ok, but now isolated per order)
		                List<OrderItem> items =
		                        orderItemRepository.findByOrderId(o.getId());

		                return toDto(o, items);
		            })
		            .toList(); */
		
	  
	
	
	@Transactional
	public Long confirmOrderAfterPayment(String razorpayOrderId, String email) {

	    Payment payment = paymentRepository
	            .findByRazorpayOrderId(razorpayOrderId)
	            .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

	    Order order = payment.getOrder();

	 // ✅ Allow retry success
	    if (order.getStatus() != OrderStatus.PENDING_PAYMENT &&
	        order.getStatus() != OrderStatus.PAYMENT_FAILED) {

	        return order.getId();
	    }

	    order.setStatus(OrderStatus.PLACED);
	    orderRepository.save(order);

	    // push websocket + notify restaurant
	    pushToCustomer(order, "Payment successful! Order placed.");
	    return order.getId();

	}
	
	
	 	
	 // GET RESTAURANT ORDERS
	 @Transactional
	 public List<OrderResponseDto> getRestaurantOrders(Long restaurantId, OrderStatus status){
		
		 List<Order> orders;
		 if(status !=null) {
			 orders = orderRepository.findByRestaurantIdAndStatus(restaurantId, status);
			 
		 }else {
			 orders = orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
		 }
		 return orders.stream()
				 .map(o -> toDto(o,orderItemRepository.findByOrderId(o.getId())))
				 .collect(Collectors.toList());
		 
	 }
	 
	//GET READY ORDERS FOR DELIVERY Partners
	 public List<OrderResponseDto> getReadyorders(){
		 
		 return orderRepository.findByStatus(OrderStatus.READY)
				 .stream().
				 map(o -> toDto(o, orderItemRepository.findByOrderId(o.getId())))
				 .collect(Collectors.toList());
	 }
	
	
	// ── WEBSOCKET PUSH ────────────────────────────────────────────────
	    // Sends message to SPECIFIC customer only
	    // /user/{customerId}/queue/order-updates
	    // Spring Security routes this to the right user's WebSocket session
	    private void pushToCustomer(Order order, String message) {
	        Map<String, Object> update = new HashMap<>();
	        update.put("orderId",   order.getId());
	        update.put("status",    order.getStatus().name());
	        update.put("message",   message);
	        update.put("timestamp", LocalDateTime.now().toString());

	        // convertAndSendToUser(userId, destination, payload)
	        // userId = customer's ID as string
	        // Spring finds which WebSocket session belongs to this user
	        messagingTemplate.convertAndSendToUser(
	                order.getCustomer().getId().toString(),
	                "/queue/order-updates",
	                update
	        );
	    }
	    // ── STATUS TRANSITION VALIDATION ──────────────────────────────────
	    // Order can ONLY move forward through the lifecycle
	    // Cannot skip steps, cannot go backward
	    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
			// TODO Auto-generated method stub
			Map<OrderStatus , List<OrderStatus>> allowed = new HashMap<>();

		    // ── Add PENDING_PAYMENT and PAYMENT_FAILED transitions ────────────
		    allowed.put(OrderStatus.PENDING_PAYMENT,
		            List.of(OrderStatus.PLACED, OrderStatus.PAYMENT_FAILED,
		                    OrderStatus.CANCELLED));
			allowed.put(OrderStatus.PLACED,
					List.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED));
			allowed.put(OrderStatus.CONFIRMED,
					List.of(OrderStatus.PREPARING, OrderStatus.CANCELLED));
			allowed.put(OrderStatus.PREPARING, 
				List.of(OrderStatus.READY));
			allowed.put(OrderStatus.READY, 
					List.of(OrderStatus.PICKED_UP));
			allowed.put(OrderStatus.PICKED_UP,
					List.of(OrderStatus.DELIVERED));
			allowed.put(OrderStatus.DELIVERED, Collections.emptyList());
			allowed.put(OrderStatus.CANCELLED,Collections.emptyList());
			
			 if(!allowed.getOrDefault(current, Collections.emptyList()).contains(next)) 
				 throw new com.fooddelivery.exception.BadRequestException(
						 "Invalid status transition" + current + "-> " + next); 
	    
			///I implemented order lifecycle validation using a state transition map, effectively modeling a finite state machine to
			 //ensure orders only move through valid states and prevent invalid transitions like skipping or reversing states.”
		}
	
	    // Status → human-readable message for customer
	    private String getStatusMessage(OrderStatus status) {
	        return switch (status) {
	            case CONFIRMED  -> "Great! Restaurant confirmed your order.";
	            case PREPARING  -> "Your food is being prepared by the kitchen.";
	            case READY      -> "Food is ready! Delivery partner on the way.";
	            case PICKED_UP  -> "Your order has been picked up.";
	            case DELIVERED  -> "Order delivered! Enjoy your meal! 🎉";
	            case CANCELLED  -> "Your order has been cancelled.";
	            default         -> "Order status updated.";
	        };
	    }
	// CONVERT ORDER ENTITY -> OrderResponseDto
	//Avoids exposing entity objects directly to frontend
	//Prevents LAZY LOADING issues in JSON Serialization
	private OrderResponseDto toDto(Order order, List<OrderItem> items) {
		// TODO Auto-generated method stub
		
		OrderResponseDto dto = new OrderResponseDto();
		dto.setOrderId(order.getId());
		dto.setCustomerName(order.getCustomer().getName());
		dto.setCustomerEmail(order.getCustomer().getEmail());
		dto.setRestaurantName(order.getRestaurant().getName());
		dto.setDeliveryAddress(order.getDeliveryAddress());
		dto.setNotes(order.getNotes());
		dto.setStatus(order.getStatus());
		dto.setTotalAmount(order.getTotalAmount());
		dto.setCreatedAt(order.getCreatedAt());
		dto.setDeliveredAt(order.getDeliveredAt());
		//you’re converting entity objects → DTO objects.
		List<OrderResponseDto.OrderItemDto> itemDtos = items.stream() //Converts list into a stream (pipeline)
				.map(i -> new OrderResponseDto.OrderItemDto( //For each OrderItem (i), create a new DTO
						i.getMenuItem().getId(),//This calls your constructor:OrderItemDto
						i.getMenuItem().getName(),
						i.getQuantity(),
						i.getPriceAtOrder()
						))
				.collect(Collectors.toList());//converts stream back into List
		dto.setItems(itemDtos);// Setting converted DTO list into response
		
		return dto;
		
		/**
		 * List<OrderResponseDto.OrderItemDto> itemDtos = new ArrayList<>();

		for (OrderItem i : items) {
    			OrderResponseDto.OrderItemDto dtoItem =
        					new OrderResponseDto.OrderItemDto(
            i.getMenuItem().getId(),
            i.getMenuItem().getName(),
            i.getQuantity(),
            i.getPriceAtOrder()
        );

    itemDtos.add(dtoItem);
}
		 * 
		 */
	}
	
	
	 
	
}
